package com.yoadyo.ecommerce.product.service;

import com.yoadyo.ecommerce.product.dto.response.ProductResponseDto;

public interface InventoryService {

    ProductResponseDto updateStock(Long id, Integer newStock);

    boolean isProductAvailable(Long id, Integer requiredQuantity);
}

