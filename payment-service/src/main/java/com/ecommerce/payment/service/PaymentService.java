package com.ecommerce.payment.service;

import com.ecommerce.common.constants.KafkaTopics;
import com.ecommerce.common.enums.PaymentMethod;
import com.ecommerce.common.enums.PaymentStatus;
import com.ecommerce.common.event.PaymentEvent;
import com.ecommerce.common.exception.BadRequestException;
import com.ecommerce.common.exception.ResourceNotFoundException;
import com.ecommerce.payment.dto.*;
import com.ecommerce.payment.entity.Payment;
import com.ecommerce.payment.entity.Refund;
import com.ecommerce.payment.mapper.PaymentMapper;
import com.ecommerce.payment.repository.PaymentRepository;
import com.ecommerce.payment.repository.RefundRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final RefundRepository refundRepository;
    private final PaymentMapper paymentMapper;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Value("${app.payment.mock-mode:true}")
    private boolean mockMode;

    @Value("${app.payment.max-retry-attempts:3}")
    private int maxRetryAttempts;

    @Transactional
    public PaymentDto initiatePayment(Long userId, InitiatePaymentRequest request) {
        Payment payment = Payment.builder()
                .orderId(request.getOrderId())
                .userId(userId)
                .amount(request.getAmount())
                .currency(request.getCurrency() != null ? request.getCurrency() : "USD")
                .method(PaymentMethod.valueOf(request.getPaymentMethod()))
                .status(PaymentStatus.INITIATED)
                .build();

        payment = paymentRepository.save(payment);

        try {
            // Mock payment processing
            String transactionId = processPayment(payment);
            payment.setTransactionId(transactionId);
            payment.setStatus(PaymentStatus.SUCCESS);
            payment.setProviderPaymentId("prov_" + UUID.randomUUID().toString().substring(0, 8));
            payment = paymentRepository.save(payment);

            PaymentEvent event = PaymentEvent.success(payment.getId(), payment.getOrderId(),
                    userId, payment.getAmount(), payment.getMethod().name(), transactionId);
            kafkaTemplate.send(KafkaTopics.PAYMENT_SUCCESS, event);

            log.info("Payment successful for order: {}", request.getOrderId());
        } catch (Exception e) {
            payment.setStatus(PaymentStatus.FAILED);
            payment.setFailureReason(e.getMessage());
            payment.setRetryCount(payment.getRetryCount() + 1);
            paymentRepository.save(payment);

            PaymentEvent event = PaymentEvent.failed(payment.getId(), payment.getOrderId(),
                    userId, payment.getAmount(), payment.getMethod().name(), e.getMessage());
            kafkaTemplate.send(KafkaTopics.PAYMENT_FAILED, event);

            log.error("Payment failed for order: {}", request.getOrderId(), e);
        }

        return paymentMapper.toDto(payment);
    }

    @Transactional
    public PaymentDto processRefund(Long paymentId, RefundRequest request) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment", "id", paymentId));

        if (payment.getStatus() != PaymentStatus.SUCCESS) {
            throw new BadRequestException("Can only refund successful payments");
        }

        BigDecimal totalRefunded = payment.getRefundedAmount().add(request.getAmount());
        if (totalRefunded.compareTo(payment.getAmount()) > 0) {
            throw new BadRequestException("Refund amount exceeds payment amount");
        }

        Refund refund = Refund.builder()
                .payment(payment)
                .amount(request.getAmount())
                .reason(request.getReason())
                .status(PaymentStatus.SUCCESS) // Mock: immediate success
                .providerRefundId("ref_" + UUID.randomUUID().toString().substring(0, 8))
                .build();
        refundRepository.save(refund);

        payment.setRefundedAmount(totalRefunded);
        payment.setStatus(totalRefunded.compareTo(payment.getAmount()) >= 0 ?
                PaymentStatus.REFUNDED : PaymentStatus.PARTIALLY_REFUNDED);
        paymentRepository.save(payment);

        return paymentMapper.toDto(payment);
    }

    public PaymentDto getPayment(Long paymentId) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment", "id", paymentId));
        return paymentMapper.toDto(payment);
    }

    public List<PaymentDto> getPaymentsByOrder(Long orderId) {
        return paymentMapper.toDtoList(paymentRepository.findByOrderId(orderId));
    }

    public List<PaymentDto> getTransactionHistory(Long userId, int page, int size) {
        Page<Payment> payments = paymentRepository.findByUserId(userId,
                PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt")));
        return paymentMapper.toDtoList(payments.getContent());
    }

    private String processPayment(Payment payment) {
        if (mockMode) {
            // Simulate payment processing
            return "TXN_" + UUID.randomUUID().toString().substring(0, 12).toUpperCase();
        }
        // Real payment integration would go here (Stripe, Razorpay)
        throw new UnsupportedOperationException("Real payment providers not configured");
    }
}