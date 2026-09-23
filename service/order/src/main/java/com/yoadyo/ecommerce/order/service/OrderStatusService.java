package com.yoadyo.ecommerce.order.service;

import com.yoadyo.ecommerce.order.enums.OrderStatus;

public interface OrderStatusService {

    void validateStatusTransition(OrderStatus currentStatus, OrderStatus newStatus);

    void validateCancellation(OrderStatus currentStatus);
}

