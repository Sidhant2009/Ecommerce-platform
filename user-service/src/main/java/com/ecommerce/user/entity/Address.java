package com.ecommerce.user.entity;

import com.ecommerce.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

@Entity
@Table(name = "addresses", indexes = {
    @Index(name = "idx_address_user", columnList = "user_id"),
    @Index(name = "idx_address_type", columnList = "address_type")
})
@Getter @Setter @SuperBuilder @NoArgsConstructor @AllArgsConstructor
public class Address extends BaseEntity {

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "address_type", nullable = false, length = 20)
    private String addressType; // SHIPPING, BILLING

    @Column(name = "label", length = 50)
    private String label; // Home, Office, etc.

    @Column(name = "full_name", length = 100)
    private String fullName;

    @Column(nullable = false, length = 200)
    private String street;

    @Column(length = 200)
    private String street2;

    @Column(nullable = false, length = 100)
    private String city;

    @Column(nullable = false, length = 100)
    private String state;

    @Column(name = "zip_code", nullable = false, length = 20)
    private String zipCode;

    @Column(nullable = false, length = 100)
    private String country;

    @Column(length = 20)
    private String phone;

    @Column(name = "is_default")
    @Builder.Default
    private Boolean isDefault = false;
}