package com.ecommerce.shipping.entity;

import com.ecommerce.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "tracking_events")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class TrackingEvent extends BaseEntity {
    private String trackingNumber;
    private String eventDescription;
    private String location;
    @Enumerated(EnumType.STRING)
    private ShipmentStatus status;
    private LocalDateTime eventTime;
}