package com.ecommerce.order.service;

import com.ecommerce.common.enums.OrderStatus;
import com.ecommerce.common.exception.BadRequestException;
import com.ecommerce.common.exception.ResourceNotFoundException;
import com.ecommerce.order.dto.CancelOrderRequest;
import com.ecommerce.order.dto.CreateOrderRequest;
import com.ecommerce.order.dto.OrderDto;
import com.ecommerce.order.entity.Order;
import com.ecommerce.order.mapper.OrderMapper;
import com.ecommerce.order.repository.OrderRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock private OrderRepository orderRepository;
    @Mock private OrderMapper orderMapper;
    @Mock private KafkaTemplate<String, Object> kafkaTemplate;

    @InjectMocks
    private OrderService orderService;

    @Test
    void createOrder_shouldSucceed() {
        CreateOrderRequest.OrderItemRequest item = CreateOrderRequest.OrderItemRequest.builder()
                .productId(1L).productName("Product").sku("SKU1")
                .quantity(2).price(BigDecimal.valueOf(50.00)).build();

        CreateOrderRequest request = CreateOrderRequest.builder()
                .items(List.of(item))
                .shippingAddress("123 Test St")
                .paymentMethod("STRIPE")
                .build();

        when(orderRepository.save(any(Order.class))).thenAnswer(inv -> {
            Order o = inv.getArgument(0);
            try {
                var idField = o.getClass().getSuperclass().getDeclaredField("id");
                idField.setAccessible(true);
                idField.set(o, 1L);
            } catch (Exception e) {}
            return o;
        });

        OrderDto dto = OrderDto.builder().id(1L).orderNumber("ORD-20260101-123456")
                .status("PENDING").totalAmount(BigDecimal.valueOf(118.00)).build();
        when(orderMapper.toDto(any(Order.class))).thenReturn(dto);

        OrderDto result = orderService.createOrder(1L, request);

        assertThat(result).isNotNull();
        assertThat(result.getStatus()).isEqualTo("PENDING");
        verify(kafkaTemplate).send(eq("order-created"), any());
    }

    @Test
    void cancelOrder_pendingOrder_shouldSucceed() {
        Order order = Order.builder()
                .userId(1L).orderNumber("ORD-001").status(OrderStatus.PENDING).build();
        try {
            var idField = order.getClass().getSuperclass().getDeclaredField("id");
            idField.setAccessible(true);
            idField.set(order, 1L);
        } catch (Exception e) {}

        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(orderRepository.save(any(Order.class))).thenReturn(order);
        when(orderMapper.toDto(any(Order.class))).thenReturn(
                OrderDto.builder().id(1L).status("CANCELLED").build());

        CancelOrderRequest request = CancelOrderRequest.builder().reason("Changed my mind").build();
        OrderDto result = orderService.cancelOrder(1L, 1L, request);

        assertThat(result.getStatus()).isEqualTo("CANCELLED");
    }

    @Test
    void cancelOrder_deliveredOrder_shouldThrow() {
        Order order = Order.builder()
                .userId(1L).orderNumber("ORD-001").status(OrderStatus.DELIVERED).build();
        try {
            var idField = order.getClass().getSuperclass().getDeclaredField("id");
            idField.setAccessible(true);
            idField.set(order, 1L);
        } catch (Exception e) {}

        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

        assertThatThrownBy(() -> orderService.cancelOrder(1L, 1L,
                CancelOrderRequest.builder().reason("test").build()))
                .isInstanceOf(BadRequestException.class);
    }
}