package com.ecommerce.order.mapper;

import com.ecommerce.order.dto.*;
import com.ecommerce.order.entity.*;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface OrderMapper {
    @Mapping(source = "status", target = "status")
    @Mapping(source = "paymentStatus", target = "paymentStatus")
    OrderDto toDto(Order entity);

    List<OrderDto> toDtoList(List<Order> entities);

    OrderItemDto itemToDto(OrderItem entity);

    @Mapping(source = "createdAt", target = "timestamp")
    OrderStatusHistoryDto historyToDto(OrderStatusHistory entity);
}