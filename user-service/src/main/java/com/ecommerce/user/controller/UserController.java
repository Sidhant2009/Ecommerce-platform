package com.ecommerce.user.controller;

import com.ecommerce.common.dto.ApiResponse;
import com.ecommerce.user.dto.*;
import com.ecommerce.user.service.AddressService;
import com.ecommerce.user.service.UserProfileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
@Tag(name = "User", description = "User Profile and Address APIs")
public class UserController {

    private final UserProfileService profileService;
    private final AddressService addressService;

    @GetMapping("/me")
    @Operation(summary = "Get current user profile")
    public ResponseEntity<ApiResponse<UserProfileDto>> getMyProfile(
            @RequestHeader("X-User-Id") Long userId) {
        return ResponseEntity.ok(ApiResponse.success(profileService.getProfile(userId)));
    }

    @PutMapping("/me")
    @Operation(summary = "Update current user profile")
    public ResponseEntity<ApiResponse<UserProfileDto>> updateMyProfile(
            @RequestHeader("X-User-Id") Long userId,
            @Valid @RequestBody UpdateProfileRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Profile updated", profileService.updateProfile(userId, request)));
    }

    @GetMapping("/me/addresses")
    @Operation(summary = "Get all addresses for current user")
    public ResponseEntity<ApiResponse<List<AddressDto>>> getMyAddresses(
            @RequestHeader("X-User-Id") Long userId) {
        return ResponseEntity.ok(ApiResponse.success(addressService.getUserAddresses(userId)));
    }

    @GetMapping("/me/addresses/{id}")
    @Operation(summary = "Get specific address")
    public ResponseEntity<ApiResponse<AddressDto>> getAddress(
            @RequestHeader("X-User-Id") Long userId, @PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(addressService.getAddress(userId, id)));
    }

    @PostMapping("/me/addresses")
    @Operation(summary = "Create new address")
    public ResponseEntity<ApiResponse<AddressDto>> createAddress(
            @RequestHeader("X-User-Id") Long userId, @Valid @RequestBody AddressRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Address created", addressService.createAddress(userId, request)));
    }

    @PutMapping("/me/addresses/{id}")
    @Operation(summary = "Update address")
    public ResponseEntity<ApiResponse<AddressDto>> updateAddress(
            @RequestHeader("X-User-Id") Long userId, @PathVariable Long id,
            @Valid @RequestBody AddressRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Address updated", addressService.updateAddress(userId, id, request)));
    }

    @DeleteMapping("/me/addresses/{id}")
    @Operation(summary = "Delete address")
    public ResponseEntity<ApiResponse<Void>> deleteAddress(
            @RequestHeader("X-User-Id") Long userId, @PathVariable Long id) {
        addressService.deleteAddress(userId, id);
        return ResponseEntity.ok(ApiResponse.success("Address deleted", null));
    }
}