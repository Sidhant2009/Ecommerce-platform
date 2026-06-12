package com.ecommerce.common.event;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;
import java.util.List;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class OrderCreatedEvent extends BaseEvent {
    private Long orderId;
    private String orderNumber;
    private Long userId;
    private BigDecimal totalAmount;
    private List<OrderItemEvent> items;
    private String shippingAddress;
    private String paymentMethod;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OrderItemEvent {
        private Long productId;
        private Long variantId;
        private String productName;
        private String sku;
        private Integer quantity;
        private BigDecimal price;
    }

    public static OrderCreatedEvent create(Long orderId, String orderNumber, Long userId,
                                           BigDecimal totalAmount, List<OrderItemEvent> items,
                                           String shippingAddress, String paymentMethod) {
        OrderCreatedEvent event = OrderCreatedEvent.builder()
                .orderId(orderId)
                .orderNumber(orderNumber)
                .userId(userId)
                .totalAmount(totalAmount)
                .items(items)
                .shippingAddress(shippingAddress)
                .paymentMethod(paymentMethod)
                .build();
        event.init("ORDER_CREATED", "order-service");
        return event;
    }
}