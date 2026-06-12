package com.ecommerce.common.event;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class InventoryUpdateEvent extends BaseEvent {
    private Long productId;
    private Long variantId;
    private String sku;
    private Integer oldStock;
    private Integer newStock;
    private boolean lowStock;

    public static InventoryUpdateEvent create(Long productId, Long variantId, String sku,
                                               Integer oldStock, Integer newStock) {
        InventoryUpdateEvent event = InventoryUpdateEvent.builder()
                .productId(productId)
                .variantId(variantId)
                .sku(sku)
                .oldStock(oldStock)
                .newStock(newStock)
                .lowStock(newStock < 10)
                .build();
        event.init(newStock < 10 ? "LOW_STOCK_ALERT" : "INVENTORY_UPDATED", "product-service");
        return event;
    }
}