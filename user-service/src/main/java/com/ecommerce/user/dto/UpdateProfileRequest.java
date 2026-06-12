package com.ecommerce.user.dto;

import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class UpdateProfileRequest {
    @Size(max = 50) private String firstName;
    @Size(max = 50) private String lastName;
    @Size(max = 20) private String phone;
    @Size(max = 500) private String bio;
    private LocalDate dateOfBirth;
    @Size(max = 20) private String gender;
    private String avatarUrl;
}