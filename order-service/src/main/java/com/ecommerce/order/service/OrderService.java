package com.ecommerce.order.service;

import com.ecommerce.common.constants.KafkaTopics;
import com.ecommerce.common.dto.PageResponse;
import com.ecommerce.common.enums.OrderStatus;
import com.ecommerce.common.enums.PaymentStatus;
import com.ecommerce.common.event.OrderCreatedEvent;
import com.ecommerce.common.event.OrderStatusChangedEvent;
import com.ecommerce.common.exception.BadRequestException;
import com.ecommerce.common.exception.ResourceNotFoundException;
import com.ecommerce.order.dto.*;
import com.ecommerce.order.entity.*;
import com.ecommerce.order.mapper.OrderMapper;
import com.ecommerce.order.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderMapper orderMapper;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Value("${app.order.tax-rate:0.18}")
    private double taxRate;

    @Value("${app.order.shipping-cost:49.00}")
    private BigDecimal shippingCost = BigDecimal.valueOf(49.00);

    @Value("${app.order.free-shipping-threshold:500.00}")
    private BigDecimal freeShippingThreshold = BigDecimal.valueOf(500.00);

    private static final Set<OrderStatus> CANCELLABLE = Set.of(OrderStatus.PENDING, OrderStatus.CONFIRMED);

    @Transactional
    public OrderDto createOrder(Long userId, CreateOrderRequest request) {
        // Calculate totals
        BigDecimal subtotal = BigDecimal.ZERO;
        for (CreateOrderRequest.OrderItemRequest item : request.getItems()) {
            subtotal = subtotal.add(item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())));
        }

        BigDecimal tax = subtotal.multiply(BigDecimal.valueOf(taxRate));
        BigDecimal shipping = subtotal.compareTo(freeShippingThreshold) >= 0 ? BigDecimal.ZERO : shippingCost;
        BigDecimal total = subtotal.add(tax).add(shipping);

        String orderNumber = generateOrderNumber();

        Order order = Order.builder()
                .userId(userId)
                .orderNumber(orderNumber)
                .status(OrderStatus.PENDING)
                .subtotal(subtotal)
                .tax(tax)
                .shippingCost(shipping)
                .totalAmount(total)
                .discount(BigDecimal.ZERO)
                .couponCode(request.getCouponCode())
                .shippingAddress(request.getShippingAddress())
                .billingAddress(request.getBillingAddress() != null ? request.getBillingAddress() : request.getShippingAddress())
                .paymentMethod(request.getPaymentMethod())
                .paymentStatus(PaymentStatus.PENDING)
                .notes(request.getNotes())
                .build();

        // Add items
        for (var itemReq : request.getItems()) {
            OrderItem item = OrderItem.builder()
                    .order(order)
                    .productId(itemReq.getProductId())
                    .variantId(itemReq.getVariantId())
                    .productName(itemReq.getProductName())
                    .sku(itemReq.getSku())
                    .quantity(itemReq.getQuantity())
                    .price(itemReq.getPrice())
                    .totalPrice(itemReq.getPrice().multiply(BigDecimal.valueOf(itemReq.getQuantity())))
                    .build();
            order.getItems().add(item);
        }

        // Add initial status history
        OrderStatusHistory history = OrderStatusHistory.builder()
                .order(order)
                .newStatus(OrderStatus.PENDING)
                .changedBy(userId)
                .notes("Order created")
                .build();
        order.getStatusHistory().add(history);

        order = orderRepository.save(order);

        // Send Kafka event
        List<OrderCreatedEvent.OrderItemEvent> itemEvents = order.getItems().stream()
                .map(i -> new OrderCreatedEvent.OrderItemEvent(
                        i.getProductId(), i.getVariantId(), i.getProductName(),
                        i.getSku(), i.getQuantity(), i.getPrice()))
                .collect(Collectors.toList());

        OrderCreatedEvent event = OrderCreatedEvent.create(
                order.getId(), order.getOrderNumber(), userId,
                total, itemEvents, request.getShippingAddress(), request.getPaymentMethod());
        kafkaTemplate.send(KafkaTopics.ORDER_CREATED, event);

        log.info("Order created: {}", orderNumber);
        return orderMapper.toDto(order);
    }

    public OrderDto getOrder(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order", "id", orderId));
        return orderMapper.toDto(order);
    }

    public OrderDto getOrderByNumber(String orderNumber) {
        Order order = orderRepository.findByOrderNumber(orderNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Order", "orderNumber", orderNumber));
        return orderMapper.toDto(order);
    }

    public PageResponse<OrderDto> getUserOrders(Long userId, int page, int size) {
        Page<Order> orders = orderRepository.findByUserId(userId,
                PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt")));
        List<OrderDto> dtos = orderMapper.toDtoList(orders.getContent());
        return PageResponse.<OrderDto>builder()
                .content(dtos).page(orders.getNumber()).size(orders.getSize())
                .totalElements(orders.getTotalElements()).totalPages(orders.getTotalPages())
                .first(orders.isFirst()).last(orders.isLast()).build();
    }

    @Transactional
    public OrderDto cancelOrder(Long orderId, Long userId, CancelOrderRequest request) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order", "id", orderId));

        if (!order.getUserId().equals(userId)) {
            throw new BadRequestException("You can only cancel your own orders");
        }
        if (!CANCELLABLE.contains(order.getStatus())) {
            throw new BadRequestException("Order cannot be cancelled at status: " + order.getStatus());
        }

        OrderStatus oldStatus = order.getStatus();
        order.setStatus(OrderStatus.CANCELLED);
        order.setCancelledAt(LocalDateTime.now());
        order.setCancelReason(request.getReason());

        OrderStatusHistory history = OrderStatusHistory.builder()
                .order(order).oldStatus(oldStatus).newStatus(OrderStatus.CANCELLED)
                .changedBy(userId).notes(request.getReason()).build();
        order.getStatusHistory().add(history);

        order = orderRepository.save(order);

        OrderStatusChangedEvent event = OrderStatusChangedEvent.create(
                order.getId(), order.getOrderNumber(), userId, oldStatus.name(), OrderStatus.CANCELLED.name());
        kafkaTemplate.send(KafkaTopics.ORDER_CANCELLED, event);

        return orderMapper.toDto(order);
    }

    @Transactional
    public OrderDto updateOrderStatus(Long orderId, OrderStatus newStatus, Long changedBy, String notes) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order", "id", orderId));

        OrderStatus oldStatus = order.getStatus();
        order.setStatus(newStatus);

        if (newStatus == OrderStatus.DELIVERED) {
            order.setDeliveredAt(LocalDateTime.now());
        }

        OrderStatusHistory history = OrderStatusHistory.builder()
                .order(order).oldStatus(oldStatus).newStatus(newStatus)
                .changedBy(changedBy).notes(notes).build();
        order.getStatusHistory().add(history);

        order = orderRepository.save(order);

        OrderStatusChangedEvent event = OrderStatusChangedEvent.create(
                order.getId(), order.getOrderNumber(), order.getUserId(), oldStatus.name(), newStatus.name());
        kafkaTemplate.send(KafkaTopics.ORDER_STATUS_CHANGED, event);

        return orderMapper.toDto(order);
    }

    public OrderDto getTracking(Long orderId) {
        return getOrder(orderId); // tracking info is part of order
    }

    private String generateOrderNumber() {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String random = String.format("%06d", ThreadLocalRandom.current().nextInt(999999));
        return "ORD-" + timestamp + "-" + random;
    }
}