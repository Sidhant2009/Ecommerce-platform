package com.ecommerce.coupon.service;

import com.ecommerce.common.exception.BadRequestException;
import com.ecommerce.common.exception.ResourceNotFoundException;
import com.ecommerce.coupon.dto.*;
import com.ecommerce.coupon.entity.*;
import com.ecommerce.coupon.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CouponServiceImpl {
    private final CouponRepository couponRepo;
    private final CouponUsageRepository usageRepo;

    @Transactional
    public CouponDto createCoupon(CouponRequest req, String createdBy) {
        Coupon c = Coupon.builder()
            .code(req.getCode().toUpperCase()).description(req.getDescription())
            .type(CouponType.valueOf(req.getType()))
            .discountValue(req.getDiscountValue())
            .minimumOrderAmount(req.getMinimumOrderAmount())
            .maximumDiscount(req.getMaximumDiscount())
            .usageLimit(req.getUsageLimit()).usedCount(0)
            .applicableCategory(req.getApplicableCategory())
            .validFrom(req.getValidFrom() != null ? req.getValidFrom() : LocalDateTime.now())
            .validUntil(req.getValidUntil() != null ? req.getValidUntil() : LocalDateTime.now().plusDays(30))
            .createdBy(createdBy).build();
        c = couponRepo.save(c);
        return toDto(c);
    }

    public List<CouponDto> getAllCoupons() {
        return couponRepo.findAll().stream().map(this::toDto).toList();
    }

    public List<CouponDto> getActiveCoupons() {
        return couponRepo.findByStatus(CouponStatus.ACTIVE).stream().map(this::toDto).toList();
    }

    public CouponValidationResponse applyCoupon(ApplyCouponRequest req) {
        Coupon c = couponRepo.findByCode(req.getCode().toUpperCase())
            .orElseThrow(() -> new ResourceNotFoundException("Coupon not found"));

        if (c.getStatus() != CouponStatus.ACTIVE)
            return CouponValidationResponse.builder().valid(false).message("Coupon is inactive").build();
        if (LocalDateTime.now().isAfter(c.getValidUntil()))
            return CouponValidationResponse.builder().valid(false).message("Coupon has expired").build();
        if (c.getMinimumOrderAmount() != null && req.getOrderAmount().compareTo(c.getMinimumOrderAmount()) < 0)
            return CouponValidationResponse.builder().valid(false).message("Minimum order amount not met").build();
        if (c.getUsageLimit() != null && c.getUsedCount() >= c.getUsageLimit())
            return CouponValidationResponse.builder().valid(false).message("Coupon usage limit reached").build();
        if (usageRepo.countByCouponCodeAndUserId(c.getCode(), req.getUserId()) >= 1)
            return CouponValidationResponse.builder().valid(false).message("Coupon already used by this user").build();

        BigDecimal discount;
        if (c.getType() == CouponType.PERCENTAGE) {
            discount = req.getOrderAmount().multiply(c.getDiscountValue()).divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);
            if (c.getMaximumDiscount() != null && discount.compareTo(c.getMaximumDiscount()) > 0) discount = c.getMaximumDiscount();
        } else if (c.getType() == CouponType.FREE_SHIPPING) {
            discount = new BigDecimal("0");
        } else {
            discount = c.getDiscountValue();
        }

        BigDecimal finalAmount = req.getOrderAmount().subtract(discount);
        if (finalAmount.compareTo(BigDecimal.ZERO) < 0) finalAmount = BigDecimal.ZERO;

        return CouponValidationResponse.builder()
            .valid(true).message("Coupon applied successfully")
            .discountAmount(discount).finalAmount(finalAmount).couponCode(c.getCode()).build();
    }

    @Transactional
    public void recordUsage(String code, Long userId, Long orderId, BigDecimal discount) {
        usageRepo.save(CouponUsage.builder()
            .couponCode(code).userId(userId).orderId(orderId)
            .discountApplied(discount).usedAt(LocalDateTime.now()).build());
        Coupon c = couponRepo.findByCode(code).orElseThrow(() -> new ResourceNotFoundException("Coupon not found"));
        c.setUsedCount(c.getUsedCount() + 1);
        couponRepo.save(c);
    }

    @Transactional
    public CouponDto deactivateCoupon(String code) {
        Coupon c = couponRepo.findByCode(code.toUpperCase())
            .orElseThrow(() -> new ResourceNotFoundException("Coupon not found"));
        c.setStatus(CouponStatus.DEACTIVATED);
        return toDto(couponRepo.save(c));
    }

    private CouponDto toDto(Coupon c) {
        return CouponDto.builder()
            .id(c.getId()).code(c.getCode()).description(c.getDescription())
            .type(c.getType().name()).status(c.getStatus().name())
            .discountValue(c.getDiscountValue()).minimumOrderAmount(c.getMinimumOrderAmount())
            .maximumDiscount(c.getMaximumDiscount()).usageLimit(c.getUsageLimit())
            .usedCount(c.getUsedCount()).validFrom(c.getValidFrom()).validUntil(c.getValidUntil()).build();
    }
}