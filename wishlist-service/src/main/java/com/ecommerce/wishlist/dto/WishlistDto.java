package com.ecommerce.wishlist.dto;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class WishlistDto {
    private Long id;
    private Long userId;
    private Long productId;
    private String productName;
    private String imageUrl;
    private BigDecimal price;
    private LocalDateTime addedAt;
}