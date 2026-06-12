package com.ecommerce.cart.service;

import com.ecommerce.cart.dto.*;
import com.ecommerce.cart.entity.Cart;
import com.ecommerce.cart.entity.CartItem;
import com.ecommerce.cart.feign.ProductServiceClient;
import com.ecommerce.cart.repository.CartRepository;
import com.ecommerce.common.exception.BadRequestException;
import com.ecommerce.common.exception.ResourceNotFoundException;
import com.ecommerce.product.dto.ProductDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class CartService {

    private final CartRepository cartRepository;
    private final ProductServiceClient productServiceClient;

    public CartDto getCart(Long userId) {
        Cart cart = getOrCreateCart(userId);
        return toDto(cart);
    }

    @Transactional
    public CartDto addItem(Long userId, AddToCartRequest request) {
        Cart cart = getOrCreateCart(userId);

        // Fetch product details from product service
        ProductDto product = productServiceClient.getProductById(request.getProductId()).getData();
        if (product == null || !Boolean.TRUE.equals(product.getIsActive())) {
            throw new BadRequestException("Product is not available");
        }
        if (product.getStock() < request.getQuantity()) {
            throw new BadRequestException("Insufficient stock");
        }

        // Check if item already in cart
        CartItem existingItem = cart.getItems().stream()
                .filter(i -> i.getProductId().equals(request.getProductId()) &&
                        (request.getVariantId() == null || request.getVariantId().equals(i.getVariantId())))
                .findFirst().orElse(null);

        if (existingItem != null) {
            existingItem.setQuantity(existingItem.getQuantity() + request.getQuantity());
        } else {
            CartItem item = CartItem.builder()
                    .cart(cart)
                    .productId(product.getId())
                    .variantId(request.getVariantId())
                    .productName(product.getName())
                    .sku(product.getSku())
                    .quantity(request.getQuantity())
                    .price(product.getPrice())
                    .build();
            cart.getItems().add(item);
        }

        cart = cartRepository.save(cart);
        return toDto(cart);
    }

    @Transactional
    public CartDto updateItem(Long userId, Long itemId, UpdateCartItemRequest request) {
        Cart cart = getCartByUserId(userId);
        CartItem item = cart.getItems().stream()
                .filter(i -> i.getId().equals(itemId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Cart item", "id", itemId));

        item.setQuantity(request.getQuantity());
        cart = cartRepository.save(cart);
        return toDto(cart);
    }

    @Transactional
    public CartDto removeItem(Long userId, Long itemId) {
        Cart cart = getCartByUserId(userId);
        cart.getItems().removeIf(i -> i.getId().equals(itemId));
        cart = cartRepository.save(cart);
        return toDto(cart);
    }

    @Transactional
    public void clearCart(Long userId) {
        Cart cart = getCartByUserId(userId);
        cart.getItems().clear();
        cart.setCouponCode(null);
        cart.setDiscount(BigDecimal.ZERO);
        cartRepository.save(cart);
    }

    private Cart getOrCreateCart(Long userId) {
        return cartRepository.findByUserId(userId)
                .orElseGet(() -> {
                    Cart cart = Cart.builder().userId(userId).discount(BigDecimal.ZERO).build();
                    return cartRepository.save(cart);
                });
    }

    private Cart getCartByUserId(Long userId) {
        return cartRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart", "userId", userId));
    }

    private CartDto toDto(Cart cart) {
        return CartDto.builder()
                .id(cart.getId())
                .userId(cart.getUserId())
                .items(cart.getItems().stream().map(i -> CartItemDto.builder()
                        .id(i.getId())
                        .productId(i.getProductId())
                        .variantId(i.getVariantId())
                        .productName(i.getProductName())
                        .sku(i.getSku())
                        .imageUrl(i.getImageUrl())
                        .quantity(i.getQuantity())
                        .price(i.getPrice())
                        .totalPrice(i.getTotalPrice())
                        .build()).collect(Collectors.toList()))
                .itemCount(cart.getItemCount())
                .subtotal(cart.getSubtotal())
                .discount(cart.getDiscount())
                .total(cart.getTotal())
                .couponCode(cart.getCouponCode())
                .build();
    }
}