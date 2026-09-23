package com.yoadyo.ecommerce.order.saga;

import com.yoadyo.ecommerce.order.dto.request.CreateOrderRequest;
import com.yoadyo.ecommerce.order.dto.response.PurchaseProductResponseDto;
import com.yoadyo.ecommerce.order.entity.Order;
import com.yoadyo.ecommerce.order.entity.OrderItem;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class OrderSagaContext {

    private final CreateOrderRequest request;
    private final String orderNumber;
    private PurchaseProductResponseDto reservationResponse;
    private Order savedOrder;
    private List<OrderItem> orderItems;

    public OrderSagaContext(CreateOrderRequest request, String orderNumber) {
        this.request = request;
        this.orderNumber = orderNumber;
    }
}
