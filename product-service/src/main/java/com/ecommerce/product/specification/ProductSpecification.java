package com.ecommerce.product.specification;

import com.ecommerce.product.dto.ProductSearchRequest;
import com.ecommerce.product.entity.Product;
import org.springframework.data.jpa.domain.Specification;

import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;

public class ProductSpecification {

    public static Specification<Product> search(ProductSearchRequest request) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (request.getQuery() != null && !request.getQuery().isBlank()) {
                String search = "%" + request.getQuery().toLowerCase() + "%";
                predicates.add(cb.or(
                    cb.like(cb.lower(root.get("name")), search),
                    cb.like(cb.lower(root.get("description")), search),
                    cb.like(cb.lower(root.get("brand")), search),
                    cb.like(cb.lower(root.get("tags")), search)
                ));
            }
            if (request.getCategoryId() != null) {
                predicates.add(cb.equal(root.get("category").get("id"), request.getCategoryId()));
            }
            if (request.getBrand() != null && !request.getBrand().isBlank()) {
                predicates.add(cb.equal(cb.lower(root.get("brand")), request.getBrand().toLowerCase()));
            }
            if (request.getMinPrice() != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("price"), request.getMinPrice()));
            }
            if (request.getMaxPrice() != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("price"), request.getMaxPrice()));
            }
            if (request.getIsActive() != null) {
                predicates.add(cb.equal(root.get("isActive"), request.getIsActive()));
            }
            if (request.getIsApproved() != null) {
                predicates.add(cb.equal(root.get("isApproved"), request.getIsApproved()));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}