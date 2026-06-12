package com.ecommerce.coupon.entity;

import com.ecommerce.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "coupon_usages")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class CouponUsage extends BaseEntity {
    private String couponCode;
    private Long userId;
    private Long orderId;
    private BigDecimal discountApplied;
    private LocalDateTime usedAt;
}