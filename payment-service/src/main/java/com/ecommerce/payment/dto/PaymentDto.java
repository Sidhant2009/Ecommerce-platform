package com.ecommerce.payment.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class PaymentDto {
    private Long id;
    private Long orderId;
    private Long userId;
    private BigDecimal amount;
    private String currency;
    private String method;
    private String status;
    private String transactionId;
    private String providerPaymentId;
    private Integer retryCount;
    private BigDecimal refundedAmount;
    private String failureReason;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}