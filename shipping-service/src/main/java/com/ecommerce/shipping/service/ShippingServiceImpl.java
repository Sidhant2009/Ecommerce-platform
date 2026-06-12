package com.ecommerce.shipping.service;

import com.ecommerce.common.exception.ResourceNotFoundException;
import com.ecommerce.shipping.dto.*;
import com.ecommerce.shipping.entity.*;
import com.ecommerce.shipping.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ShippingServiceImpl {
    private final ShipmentRepository shipmentRepo;
    private final TrackingEventRepository trackingRepo;

    @Transactional
    public ShipmentDto createShipment(ShipmentRequest req) {
        String trackingNum = "EC" + UUID.randomUUID().toString().replace("-","").substring(0,12).toUpperCase();
        Shipment s = Shipment.builder()
            .trackingNumber(trackingNum).orderId(req.getOrderId()).userId(req.getUserId())
            .carrier(req.getCarrier() != null ? req.getCarrier() : "SIDBANK_EXPRESS")
            .serviceType(req.getServiceType() != null ? req.getServiceType() : "STANDARD")
            .shippingCost(req.getShippingCost())
            .weight(req.getWeight())
            .originAddress(req.getOriginAddress())
            .destinationAddress(req.getDestinationAddress())
            .estimatedDelivery(LocalDate.now().plusDays(5))
            .specialInstructions(req.getSpecialInstructions())
            .build();
        s = shipmentRepo.save(s);
        addTrackingEvent(trackingNum, "Shipment created", "Warehouse", ShipmentStatus.PENDING);
        return toDto(s);
    }

    public ShipmentDto getShipment(String trackingNumber) {
        return toDto(shipmentRepo.findByTrackingNumber(trackingNumber)
            .orElseThrow(() -> new ResourceNotFoundException("Shipment not found: " + trackingNumber)));
    }

    public ShipmentDto getByOrderId(Long orderId) {
        return toDto(shipmentRepo.findByOrderId(orderId)
            .orElseThrow(() -> new ResourceNotFoundException("No shipment for order: " + orderId)));
    }

    public List<ShipmentDto> getByUserId(Long userId) {
        return shipmentRepo.findByUserId(userId).stream().map(this::toDto).toList();
    }

    @Transactional
    public ShipmentDto updateStatus(String trackingNumber, String status) {
        Shipment s = shipmentRepo.findByTrackingNumber(trackingNumber)
            .orElseThrow(() -> new ResourceNotFoundException("Shipment not found"));
        ShipmentStatus newStatus = ShipmentStatus.valueOf(status);
        s.setStatus(newStatus);
        if (newStatus == ShipmentStatus.IN_TRANSIT) s.setShippedAt(LocalDateTime.now());
        if (newStatus == ShipmentStatus.DELIVERED) s.setDeliveredAt(LocalDateTime.now());
        s = shipmentRepo.save(s);
        addTrackingEvent(trackingNumber, "Status updated to " + status, "System", newStatus);
        return toDto(s);
    }

    public List<TrackingEvent> getTrackingEvents(String trackingNumber) {
        return trackingRepo.findByTrackingNumberOrderByEventTimeDesc(trackingNumber);
    }

    private void addTrackingEvent(String trackingNumber, String desc, String location, ShipmentStatus status) {
        trackingRepo.save(TrackingEvent.builder()
            .trackingNumber(trackingNumber).eventDescription(desc)
            .location(location).status(status).eventTime(LocalDateTime.now()).build());
    }

    private ShipmentDto toDto(Shipment s) {
        return ShipmentDto.builder()
            .id(s.getId()).trackingNumber(s.getTrackingNumber()).orderId(s.getOrderId())
            .status(s.getStatus().name()).carrier(s.getCarrier()).serviceType(s.getServiceType())
            .shippingCost(s.getShippingCost()).originAddress(s.getOriginAddress())
            .destinationAddress(s.getDestinationAddress())
            .estimatedDelivery(s.getEstimatedDelivery())
            .shippedAt(s.getShippedAt()).deliveredAt(s.getDeliveredAt()).build();
    }
}