package com.ecommerce.common.constants;

public final class KafkaTopics {
    private KafkaTopics() {}

    public static final String ORDER_CREATED = "order-created";
    public static final String ORDER_CONFIRMED = "order-confirmed";
    public static final String ORDER_SHIPPED = "order-shipped";
    public static final String ORDER_DELIVERED = "order-delivered";
    public static final String ORDER_CANCELLED = "order-cancelled";
    public static final String ORDER_STATUS_CHANGED = "order-status-changed";

    public static final String PAYMENT_INITIATED = "payment-initiated";
    public static final String PAYMENT_SUCCESS = "payment-success";
    public static final String PAYMENT_FAILED = "payment-failed";
    public static final String REFUND_PROCESSED = "refund-processed";

    public static final String INVENTORY_UPDATED = "inventory-updated";
    public static final String LOW_STOCK_ALERT = "low-stock-alert";

    public static final String NOTIFICATION = "notification";
    public static final String AUDIT = "audit";
}