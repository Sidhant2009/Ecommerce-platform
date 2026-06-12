package com.ecommerce.auth.security;

import com.ecommerce.auth.entity.User;
import com.ecommerce.common.enums.Role;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.Date;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class JwtTokenProviderTest {

    @Test
    void generateAndValidateTokens() throws Exception {
        JwtTokenProvider provider = new JwtTokenProvider();

        // set private fields via reflection
        setField(provider, "jwtSecret", "my-very-secret-key-my-very-secret-key");
        setField(provider, "accessTokenExpiration", 3600000L); // 1 hour
        setField(provider, "refreshTokenExpiration", 7200000L); // 2 hours

        provider.init();

        User user = User.builder()
                .id(123L)
                .username("jdoe")
                .email("jdoe@example.com")
                .roles(Set.of(Role.CUSTOMER, Role.ADMIN))
                .build();

        String access = provider.generateAccessToken(user);
        assertNotNull(access);
        assertTrue(provider.validateToken(access));

        Long userId = provider.getUserIdFromToken(access);
        assertEquals(123L, userId.longValue());

        Date exp = provider.getExpirationDateFromToken(access);
        assertTrue(exp.after(new Date()));

        String refresh = provider.generateRefreshToken(user);
        assertNotNull(refresh);
        assertTrue(provider.validateToken(refresh));
    }

    private void setField(Object target, String name, Object value) throws Exception {
        Field f = target.getClass().getDeclaredField(name);
        f.setAccessible(true);
        f.set(target, value);
    }
}
