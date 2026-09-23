package com.yoadyo.ecommerce.order.service.impl;

import com.yoadyo.ecommerce.order.dto.OrderEventDto;
import com.yoadyo.ecommerce.order.dto.request.CreateOrderRequest;
import com.yoadyo.ecommerce.order.dto.request.OrderDto;
import com.yoadyo.ecommerce.order.entity.Order;
import com.yoadyo.ecommerce.order.enums.OrderStatus;
import com.yoadyo.ecommerce.order.exception.OrderNotFoundException;
import com.yoadyo.ecommerce.order.exception.OrderProcessingException;
import com.yoadyo.ecommerce.order.mapper.OrderMapper;
import com.yoadyo.ecommerce.order.producer.OrderEventPublisher;
import com.yoadyo.ecommerce.order.repository.OrderRepository;
import com.yoadyo.ecommerce.order.saga.ConfirmReservationCommand;
import com.yoadyo.ecommerce.order.saga.OrderSagaContext;
import com.yoadyo.ecommerce.order.saga.PersistOrderCommand;
import com.yoadyo.ecommerce.order.saga.ReserveProductsCommand;
import com.yoadyo.ecommerce.order.saga.SagaManager;
import com.yoadyo.ecommerce.order.service.OrderNumberService;
import com.yoadyo.ecommerce.order.service.OrderItemFactory;
import com.yoadyo.ecommerce.order.service.OrderService;
import com.yoadyo.ecommerce.order.service.OrderStatusService;
import com.yoadyo.ecommerce.order.service.ProductPurchaseService;
import com.yoadyo.ecommerce.order.service.UserValidationService;
import com.yoadyo.ecommerce.order.util.annotation.Auditable;
import com.yoadyo.ecommerce.order.util.constant.ExceptionMessageConstant;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

import static com.yoadyo.ecommerce.order.util.constant.AppConstant.ORDER;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final OrderMapper orderMapper;
    private final UserValidationService userValidationService;
    private final ProductPurchaseService productPurchaseService;
    private final OrderStatusService orderStatusService;
    private final OrderNumberService orderNumberService;
    private final OrderEventPublisher orderEventPublisher;
    private final OrderItemFactory orderItemFactory;

    @Override
    @Auditable(eventType = "CREATE", entityName = ORDER, action = "CREATE_ORDER")
    public OrderDto createOrder(CreateOrderRequest request) {
        try {
            userValidationService.validateUserForOrder(request.getUserId());

            String orderNumber = orderNumberService.generateOrderNumber();
            OrderSagaContext context = new OrderSagaContext(request, orderNumber);

            SagaManager sagaManager = new SagaManager();
            sagaManager.addStep(new ReserveProductsCommand(productPurchaseService, context));
            sagaManager.addStep(new PersistOrderCommand(orderRepository, orderMapper, orderItemFactory, context));
            sagaManager.addStep(new ConfirmReservationCommand(productPurchaseService, context));
            sagaManager.execute();

            Order savedOrder = context.getSavedOrder();
            publishOrderEvent(savedOrder, OrderStatus.PENDING);

            return orderMapper.toDto(savedOrder);

        } catch (Exception e) {
            throw new OrderProcessingException(
                    String.format(ExceptionMessageConstant.ORDER_CREATION_FAILED, e.getMessage()), e);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public OrderDto getOrderById(UUID orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException(
                        String.format(ExceptionMessageConstant.ORDER_NOT_FOUND, orderId)));
        return orderMapper.toDto(order);
    }

    @Override
    @Transactional(readOnly = true)
    public OrderDto getOrderByOrderNumber(String orderNumber) {
        Order order = orderRepository.findByOrderNumber(orderNumber)
                .orElseThrow(() -> new OrderNotFoundException(
                        String.format(ExceptionMessageConstant.ORDER_NOT_FOUND_BY_NUMBER, orderNumber)));
        return orderMapper.toDto(order);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<OrderDto> getOrdersByUserId(Long userId, Pageable pageable) {
        return orderRepository.findByUserIdOrderByCreatedAtDesc(userId, pageable)
                .map(orderMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<OrderDto> getAllOrders(Pageable pageable) {
        return orderRepository.findAll(pageable)
                .map(orderMapper::toDto);
    }

    @Override
    @Auditable(eventType = "UPDATE", entityName = ORDER, action = "UPDATE_ORDER_STATUS")
    public OrderDto updateOrderStatus(UUID orderId, OrderStatus status) {
        try {
            Order order = orderRepository.findById(orderId)
                    .orElseThrow(() -> new OrderNotFoundException(
                            String.format(ExceptionMessageConstant.ORDER_NOT_FOUND, orderId)));

            orderStatusService.validateStatusTransition(order.getStatus(), status);
            order.setStatus(status);

            Order savedOrder = orderRepository.save(order);
            return orderMapper.toDto(savedOrder);
        } catch (OrderNotFoundException e) {
            throw e;
        } catch (Exception e) {
            throw new OrderProcessingException(
                    String.format(ExceptionMessageConstant.ORDER_UPDATE_FAILED, e.getMessage()), e);
        }
    }

    @Override
    @Auditable(eventType = "UPDATE", entityName = ORDER, action = "CANCEL_ORDER")
    public void cancelOrder(UUID orderId) {
        try {
            Order order = orderRepository.findById(orderId)
                    .orElseThrow(() -> new OrderNotFoundException(
                            String.format(ExceptionMessageConstant.ORDER_NOT_FOUND, orderId)));

            orderStatusService.validateCancellation(order.getStatus());
            order.setStatus(OrderStatus.CANCELLED);

            orderRepository.save(order);
            publishOrderEvent(order, OrderStatus.CANCELLED);

        } catch (OrderProcessingException | OrderNotFoundException e) {
            throw e;
        } catch (Exception e) {
            throw new OrderProcessingException(
                    String.format(ExceptionMessageConstant.ORDER_CANCELLATION_FAILED, e.getMessage()), e);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderDto> getOrdersByStatus(OrderStatus status) {
        return orderRepository.findByStatusOrderByCreatedAtDesc(status, Pageable.unpaged())
                .getContent()
                .stream()
                .map(orderMapper::toDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public long getOrderCountByUserAndStatus(Long userId, OrderStatus status) {
        return orderRepository.countByUserIdAndStatus(userId, status);
    }

    private void publishOrderEvent(Order order, OrderStatus status) {
        try {
            OrderEventDto orderEvent = OrderEventDto.builder()
                    .orderId(order.getOrderId())
                    .orderNumber(order.getOrderNumber())
                    .userId(order.getUserId())
                    .status(status)
                    .totalAmount(order.getTotalAmount())
                    .createdAt(order.getCreatedAt())
                    .eventType("ORDER_" + status.name())
                    .build();

            orderEventPublisher.publishOrderEvent(orderEvent);
        } catch (Exception e) {
            log.error("Failed to publish order event for orderId {}: {}",
                    order.getOrderId(), e.getMessage());
        }
    }
}
