package com.ecommerce.coupon.repository;

import com.ecommerce.coupon.entity.Coupon;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface CouponRepository extends JpaRepository<Coupon, Long> {
    Optional<Coupon> findByCode(String code);
    List<Coupon> findByStatus(com.ecommerce.coupon.entity.CouponStatus status);
}