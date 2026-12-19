package com.foundry.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.foundry.model.User;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

class JwtServiceTest {

    private static final String SECRET = "unit-test-secret-unit-test-secret-1234567890";

    private User userWithId(long id) {
        User user = new User("Jai Sethi", "jai@example.com", "hash", "12345");
        ReflectionTestUtils.setField(user, "id", id);
        return user;
    }

    @Test
    void validTokenRoundTripsTheUser() {
        JwtService jwt = new JwtService(SECRET, 60_000);

        String token = jwt.generateToken(userWithId(7L));
        AuthUser parsed = jwt.parse(token).orElseThrow();

        assertEquals(7L, parsed.id());
        assertEquals("jai@example.com", parsed.email());
        assertEquals("Jai Sethi", parsed.name());
    }

    @Test
    void tamperedTokenIsRejected() {
        JwtService jwt = new JwtService(SECRET, 60_000);
        String token = jwt.generateToken(userWithId(7L));

        assertTrue(jwt.parse(token + "x").isEmpty());
        assertTrue(jwt.parse("not-a-jwt").isEmpty());
    }

    @Test
    void tokenSignedWithAnotherSecretIsRejected() {
        String token = new JwtService("a-completely-different-secret-key-0987654321", 60_000)
                .generateToken(userWithId(7L));

        assertTrue(new JwtService(SECRET, 60_000).parse(token).isEmpty());
    }

    @Test
    void expiredTokenIsRejected() {
        JwtService jwt = new JwtService(SECRET, -1_000);

        assertTrue(jwt.parse(jwt.generateToken(userWithId(7L))).isEmpty());
    }
}
