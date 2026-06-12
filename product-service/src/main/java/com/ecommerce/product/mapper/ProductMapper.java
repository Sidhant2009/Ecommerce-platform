package com.ecommerce.product.mapper;

import com.ecommerce.product.dto.*;
import com.ecommerce.product.entity.*;
import org.mapstruct.*;

import java.util.List;

@Mapper(componentModel = "spring", uses = {CategoryMapper.class})
public interface ProductMapper {

    @Mapping(source = "category.id", target = "categoryId")
    @Mapping(source = "category.name", target = "categoryName")
    ProductDto toDto(Product entity);

    List<ProductDto> toDtoList(List<Product> entities);

    ProductVariantDto variantToDto(ProductVariant entity);
    ProductImageDto imageToDto(ProductImage entity);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "category", ignore = true)
    @Mapping(target = "sellerId", ignore = true)
    Product toEntity(ProductRequest request);

    ProductVariant toVariantEntity(ProductRequest.VariantRequest request);
    ProductImage toImageEntity(ProductRequest.ImageRequest request);
}