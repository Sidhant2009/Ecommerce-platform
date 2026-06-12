package com.ecommerce.seller.service;

import com.ecommerce.common.exception.BadRequestException;
import com.ecommerce.common.exception.ResourceNotFoundException;
import com.ecommerce.seller.dto.*;
import com.ecommerce.seller.entity.*;
import com.ecommerce.seller.repository.SellerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SellerServiceImpl {
    private final SellerRepository repo;

    @Transactional
    public SellerDto registerSeller(Long userId, SellerRequest req) {
        if (repo.existsByUserId(userId)) throw new BadRequestException("Seller profile already exists");
        Seller s = Seller.builder()
            .userId(userId).businessName(req.getBusinessName()).businessType(req.getBusinessType())
            .gstNumber(req.getGstNumber()).panNumber(req.getPanNumber())
            .email(req.getEmail()).phone(req.getPhone())
            .address(req.getAddress()).city(req.getCity()).state(req.getState()).pincode(req.getPincode())
            .bankAccountNumber(req.getBankAccountNumber()).bankIfsc(req.getBankIfsc())
            .description(req.getDescription())
            .commissionRate(new BigDecimal("5.0")).rating(0.0)
            .build();
        s = repo.save(s);
        return toDto(s);
    }

    public SellerDto getSeller(Long userId) {
        return toDto(repo.findByUserId(userId)
            .orElseThrow(() -> new ResourceNotFoundException("Seller not found")));
    }

    public List<SellerDto> getPendingSellers() {
        return repo.findByStatus(SellerStatus.PENDING).stream().map(this::toDto).toList();
    }

    public List<SellerDto> getAllSellers() {
        return repo.findAll().stream().map(this::toDto).toList();
    }

    @Transactional
    public SellerDto approveSeller(Long sellerId, String reviewedBy) {
        Seller s = repo.findById(sellerId).orElseThrow(() -> new ResourceNotFoundException("Seller not found"));
        s.setStatus(SellerStatus.APPROVED);
        return toDto(repo.save(s));
    }

    @Transactional
    public SellerDto rejectSeller(Long sellerId, String reason) {
        Seller s = repo.findById(sellerId).orElseThrow(() -> new ResourceNotFoundException("Seller not found"));
        s.setStatus(SellerStatus.REJECTED);
        return toDto(repo.save(s));
    }

    @Transactional
    public SellerDto suspendSeller(Long sellerId) {
        Seller s = repo.findById(sellerId).orElseThrow(() -> new ResourceNotFoundException("Seller not found"));
        s.setStatus(SellerStatus.SUSPENDED);
        return toDto(repo.save(s));
    }

    private SellerDto toDto(Seller s) {
        return SellerDto.builder()
            .id(s.getId()).userId(s.getUserId()).businessName(s.getBusinessName())
            .businessType(s.getBusinessType()).gstNumber(s.getGstNumber())
            .status(s.getStatus().name()).email(s.getEmail()).phone(s.getPhone())
            .city(s.getCity()).state(s.getState())
            .commissionRate(s.getCommissionRate()).rating(s.getRating()).build();
    }
}