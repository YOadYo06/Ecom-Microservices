package com.yoadyo.ecommerce.product.service;



import com.yoadyo.ecommerce.product.dto.response.CategoryResponseDto;
import com.yoadyo.ecommerce.product.dto.request.CreateCategoryRequestDto;

import java.util.List;

public interface CategoryService {

    CategoryResponseDto createCategory(CreateCategoryRequestDto request);

    CategoryResponseDto getCategoryById(Long id);

    List<CategoryResponseDto> getAllCategories();

    List<CategoryResponseDto> getActiveCategories();



    void deleteCategory(Long id);
}