package com.ecommerce.notification.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class NotificationPreferenceDto {
    private Long id;
    private String eventType;
    private Boolean emailEnabled;
    private Boolean pushEnabled;
    private Boolean smsEnabled;
}