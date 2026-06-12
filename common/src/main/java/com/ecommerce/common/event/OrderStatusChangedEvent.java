package com.ecommerce.common.event;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class OrderStatusChangedEvent extends BaseEvent {
    private Long orderId;
    private String orderNumber;
    private Long userId;
    private String oldStatus;
    private String newStatus;

    public static OrderStatusChangedEvent create(Long orderId, String orderNumber, Long userId,
                                                  String oldStatus, String newStatus) {
        OrderStatusChangedEvent event = OrderStatusChangedEvent.builder()
                .orderId(orderId)
                .orderNumber(orderNumber)
                .userId(userId)
                .oldStatus(oldStatus)
                .newStatus(newStatus)
                .build();
        event.init("ORDER_STATUS_CHANGED", "order-service");
        return event;
    }
}