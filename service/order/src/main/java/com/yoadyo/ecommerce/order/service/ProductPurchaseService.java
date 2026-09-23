package com.yoadyo.ecommerce.order.service;

import com.yoadyo.ecommerce.order.dto.request.CreateOrderRequest;
import com.yoadyo.ecommerce.order.dto.response.PurchaseProductResponseDto;

public interface ProductPurchaseService {

    PurchaseProductResponseDto reserveProducts(CreateOrderRequest request, String orderReference);

    void confirmReservation(String orderReference);

    void releaseReservation(String orderReference);
}

