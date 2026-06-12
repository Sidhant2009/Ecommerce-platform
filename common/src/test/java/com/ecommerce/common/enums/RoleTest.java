package com.ecommerce.common.enums;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RoleTest {

    @Test
    void roleValuesContainAdmin() {
        Role r = Role.valueOf("ADMIN");
        assertEquals(Role.ADMIN, r);
        assertTrue(Role.values().length >= 1);
    }
}
