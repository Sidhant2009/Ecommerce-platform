package com.ecommerce.common.event;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class PaymentEvent extends BaseEvent {
    private Long paymentId;
    private Long orderId;
    private Long userId;
    private BigDecimal amount;
    private String paymentMethod;
    private String status;
    private String transactionId;
    private String failureReason;

    public static PaymentEvent success(Long paymentId, Long orderId, Long userId,
                                       BigDecimal amount, String paymentMethod, String transactionId) {
        PaymentEvent event = PaymentEvent.builder()
                .paymentId(paymentId)
                .orderId(orderId)
                .userId(userId)
                .amount(amount)
                .paymentMethod(paymentMethod)
                .status("SUCCESS")
                .transactionId(transactionId)
                .build();
        event.init("PAYMENT_SUCCESS", "payment-service");
        return event;
    }

    public static PaymentEvent failed(Long paymentId, Long orderId, Long userId,
                                      BigDecimal amount, String paymentMethod, String reason) {
        PaymentEvent event = PaymentEvent.builder()
                .paymentId(paymentId)
                .orderId(orderId)
                .userId(userId)
                .amount(amount)
                .paymentMethod(paymentMethod)
                .status("FAILED")
                .failureReason(reason)
                .build();
        event.init("PAYMENT_FAILED", "payment-service");
        return event;
    }
}