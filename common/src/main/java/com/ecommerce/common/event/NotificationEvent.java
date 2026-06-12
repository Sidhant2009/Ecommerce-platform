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
public class NotificationEvent extends BaseEvent {
    private Long userId;
    private String type;
    private String title;
    private String message;
    private String channel;

    public static NotificationEvent create(Long userId, String type, String title,
                                           String message, String channel) {
        NotificationEvent event = NotificationEvent.builder()
                .userId(userId)
                .type(type)
                .title(title)
                .message(message)
                .channel(channel)
                .build();
        event.init("NOTIFICATION", "notification-service");
        return event;
    }
}