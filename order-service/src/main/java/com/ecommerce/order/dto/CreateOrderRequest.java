package com.ecommerce.order.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class CreateOrderRequest {
    @NotEmpty private List<OrderItemRequest> items;
    @NotBlank private String shippingAddress;
    private String billingAddress;
    @NotBlank private String paymentMethod;
    private String couponCode;
    private String notes;

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class OrderItemRequest {
        @NotNull private Long productId;
        private Long variantId;
        @NotNull private Integer quantity;
        @NotBlank private String productName;
        @NotBlank private String sku;
        @NotNull private java.math.BigDecimal price;
    }
}