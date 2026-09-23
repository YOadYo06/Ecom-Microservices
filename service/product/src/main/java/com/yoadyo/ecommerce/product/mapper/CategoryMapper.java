package com.yoadyo.ecommerce.product.mapper;


import com.yoadyo.ecommerce.product.dto.response.CategoryResponseDto;
import com.yoadyo.ecommerce.product.dto.request.CreateCategoryRequestDto;
import com.yoadyo.ecommerce.product.entity.Category;
import org.mapstruct.*;

import java.util.List;

@Mapper(componentModel = "spring",
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface CategoryMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "isActive", constant = "true")
    Category toEntity(CreateCategoryRequestDto request);

    CategoryResponseDto toResponse(Category category);

    List<CategoryResponseDto> toResponseList(List<Category> categories);
}