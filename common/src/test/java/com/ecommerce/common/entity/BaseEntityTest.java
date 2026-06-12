package com.ecommerce.common.entity;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class BaseEntityTest {

    static class Dummy extends BaseEntity {}

    @Test
    void getterSetterRoundtrip() {
        Dummy d = new Dummy();
        d.setId(42L);
        assertEquals(42L, d.getId().longValue());

        LocalDateTime now = LocalDateTime.now();
        d.setCreatedAt(now);
        assertEquals(now, d.getCreatedAt());

        d.setVersion(3);
        assertEquals(3, d.getVersion().intValue());
    }
}
