package com.ecommerce.notification.kafka.consumer;

import com.ecommerce.common.event.OrderCreatedEvent;
import com.ecommerce.common.event.OrderStatusChangedEvent;
import com.ecommerce.common.event.PaymentEvent;
import com.ecommerce.notification.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class OrderNotificationConsumer {

    private final NotificationService notificationService;

    @KafkaListener(topics = "order-created", groupId = "notification-group")
    public void handleOrderCreated(OrderCreatedEvent event) {
        log.info("Received order created event: {}", event.getOrderNumber());
        notificationService.createNotification(
                event.getUserId(), "ORDER_CREATED",
                "Order Placed Successfully",
                "Your order #" + event.getOrderNumber() + " has been placed. Total: $" + event.getTotalAmount(),
                "IN_APP", event.getOrderNumber());
    }

    @KafkaListener(topics = "order-status-changed", groupId = "notification-group")
    public void handleOrderStatusChanged(OrderStatusChangedEvent event) {
        log.info("Received order status change: {} -> {}", event.getOldStatus(), event.getNewStatus());
        notificationService.createNotification(
                event.getUserId(), "ORDER_" + event.getNewStatus(),
                "Order " + formatStatus(event.getNewStatus()),
                "Your order #" + event.getOrderNumber() + " is now " + event.getNewStatus().toLowerCase().replace("_", " "),
                "IN_APP", event.getOrderNumber());
    }

    @KafkaListener(topics = "payment-success", groupId = "notification-group")
    public void handlePaymentSuccess(PaymentEvent event) {
        log.info("Received payment success for order: {}", event.getOrderId());
        notificationService.createNotification(
                event.getUserId(), "PAYMENT_SUCCESS",
                "Payment Successful",
                "Payment of $" + event.getAmount() + " was processed successfully. Transaction: " + event.getTransactionId(),
                "IN_APP", event.getTransactionId());
    }

    @KafkaListener(topics = "payment-failed", groupId = "notification-group")
    public void handlePaymentFailed(PaymentEvent event) {
        log.info("Received payment failed for order: {}", event.getOrderId());
        notificationService.createNotification(
                event.getUserId(), "PAYMENT_FAILED",
                "Payment Failed",
                "Payment of $" + event.getAmount() + " failed. Reason: " + event.getFailureReason(),
                "IN_APP", null);
    }

    private String formatStatus(String status) {
        return status.substring(0, 1).toUpperCase() + status.substring(1).toLowerCase().replace("_", " ");
    }
}