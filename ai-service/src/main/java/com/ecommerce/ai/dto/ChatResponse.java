package com.ecommerce.ai.dto;

import lombok.*;
import java.time.LocalDateTime;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class ChatResponse {
    private String response;
    private String sessionId;
    private String intent;
    private LocalDateTime timestamp;
}