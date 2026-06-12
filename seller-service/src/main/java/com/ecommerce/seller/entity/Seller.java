package com.ecommerce.seller.entity;

import com.ecommerce.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;

@Entity
@Table(name = "sellers")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Seller extends BaseEntity {
    @Column(nullable = false, unique = true)
    private Long userId;
    @Column(nullable = false)
    private String businessName;
    private String businessType;
    private String gstNumber;
    private String panNumber;
    @Enumerated(EnumType.STRING)
    @Builder.Default
    private SellerStatus status = SellerStatus.PENDING;
    private String email;
    private String phone;
    private String address;
    private String city;
    private String state;
    private String pincode;
    private String bankAccountNumber;
    private String bankIfsc;
    private BigDecimal commissionRate;
    private String logoUrl;
    private String description;
    private Double rating;
}