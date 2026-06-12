package com.ecommerce.ai.dto;

import jakarta.validation.constraints.*;
import lombok.*;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class ChatRequest {
    @NotBlank private String message;
    private Long userId;
    private String sessionId;
}