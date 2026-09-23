package com.yoadyo.ecommerce.product.service;

import com.yoadyo.ecommerce.product.dto.request.PurchaseProductRequestDto;
import com.yoadyo.ecommerce.product.dto.response.PurchaseProductResponseDto;

public interface PurchaseService {

    PurchaseProductResponseDto reserveInventory(PurchaseProductRequestDto request);

    void confirmReservation(String orderReference);

    void releaseReservation(String orderReference);
}

