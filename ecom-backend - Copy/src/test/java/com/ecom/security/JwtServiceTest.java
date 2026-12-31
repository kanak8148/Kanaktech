package com.ecom.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.ecom.entity.User;
import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.Test;

class JwtServiceTest {

    private final JwtService jwtService = new JwtService(
            "unit-test-secret-key-that-is-long-enough-for-hs256", 60);

    @Test
    void generatedTokenCanBeParsedBack() {
        User user = new User();
        user.setId(7L);
        user.setEmail("kanak@example.com");
        user.setRoleId(User.ROLE_ADMIN);

        String token = jwtService.generateToken(user);
        AuthUser parsed = jwtService.parse(token);

        assertEquals(7L, parsed.id());
        assertEquals("kanak@example.com", parsed.email());
        assertEquals(User.ROLE_ADMIN, parsed.roleId());
        assertEquals(true, parsed.isAdmin());
    }

    @Test
    void tamperedTokenIsRejected() {
        User user = new User();
        user.setId(1L);
        user.setEmail("a@b.com");
        user.setRoleId(User.ROLE_CUSTOMER);

        String token = jwtService.generateToken(user) + "tampered";

        assertThrows(JwtException.class, () -> jwtService.parse(token));
    }
}
