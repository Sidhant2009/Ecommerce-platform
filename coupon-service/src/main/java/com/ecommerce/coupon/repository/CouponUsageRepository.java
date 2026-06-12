package com.ecommerce.coupon.repository;

import com.ecommerce.coupon.entity.CouponUsage;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CouponUsageRepository extends JpaRepository<CouponUsage, Long> {
    List<CouponUsage> findByUserId(Long userId);
    long countByCouponCodeAndUserId(String code, Long userId);
}