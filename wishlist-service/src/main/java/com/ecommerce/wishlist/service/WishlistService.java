package com.ecommerce.wishlist.service;

import com.ecommerce.common.exception.BadRequestException;
import com.ecommerce.common.exception.ResourceNotFoundException;
import com.ecommerce.wishlist.dto.*;
import com.ecommerce.wishlist.entity.Wishlist;
import com.ecommerce.wishlist.repository.WishlistRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class WishlistService {
    private final WishlistRepository repo;

    @Transactional
    public WishlistDto addToWishlist(Long userId, WishlistRequest req) {
        if (repo.existsByUserIdAndProductId(userId, req.getProductId()))
            throw new BadRequestException("Product already in wishlist");
        Wishlist w = Wishlist.builder()
            .userId(userId).productId(req.getProductId())
            .productName(req.getProductName()).imageUrl(req.getImageUrl())
            .price(req.getPrice()).addedAt(LocalDateTime.now()).build();
        w = repo.save(w);
        return toDto(w);
    }

    public List<WishlistDto> getWishlist(Long userId) {
        return repo.findByUserIdOrderByAddedAtDesc(userId).stream().map(this::toDto).toList();
    }

    @Transactional
    public void removeFromWishlist(Long userId, Long productId) {
        Wishlist w = repo.findByUserIdAndProductId(userId, productId)
            .orElseThrow(() -> new ResourceNotFoundException("Item not in wishlist"));
        repo.delete(w);
    }

    public boolean isInWishlist(Long userId, Long productId) {
        return repo.existsByUserIdAndProductId(userId, productId);
    }

    @Transactional
    public void clearWishlist(Long userId) {
        List<Wishlist> items = repo.findByUserIdOrderByAddedAtDesc(userId);
        repo.deleteAll(items);
    }

    private WishlistDto toDto(Wishlist w) {
        return WishlistDto.builder()
            .id(w.getId()).userId(w.getUserId()).productId(w.getProductId())
            .productName(w.getProductName()).imageUrl(w.getImageUrl())
            .price(w.getPrice()).addedAt(w.getAddedAt()).build();
    }
}