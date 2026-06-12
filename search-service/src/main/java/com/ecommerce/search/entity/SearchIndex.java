package com.ecommerce.search.entity;

import com.ecommerce.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;

@Entity
@Table(name = "search_index")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class SearchIndex extends BaseEntity {
    @Column(nullable = false)
    private Long productId;
    @Column(nullable = false)
    private String name;
    @Column(length = 2000)
    private String description;
    private String brand;
    private String category;
    private BigDecimal price;
    private Double rating;
    private String imageUrl;
    @Column(length = 500)
    private String tags;
    @Builder.Default
    private Boolean isActive = true;
}