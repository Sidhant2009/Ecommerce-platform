package com.ecommerce.wishlist.dto;

import jakarta.validation.constraints.*;
import lombok.*;
import java.math.BigDecimal;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class WishlistRequest {
    @NotNull private Long productId;
    private String productName;
    private String imageUrl;
    private BigDecimal price;
}