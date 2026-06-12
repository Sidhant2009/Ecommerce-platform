package com.ecommerce.shipping.repository;

import com.ecommerce.shipping.entity.TrackingEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TrackingEventRepository extends JpaRepository<TrackingEvent, Long> {
    List<TrackingEvent> findByTrackingNumberOrderByEventTimeDesc(String trackingNumber);
}