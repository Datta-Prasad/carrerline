package com.klef.ms.sdp.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

class JwtUtilTest {

    private static final String TEST_SECRET =
            "careerlink-test-only-secret-at-least-32-bytes-long";
    private JwtUtil jwtUtil;

    @BeforeEach
    void setUp() {
        jwtUtil = new JwtUtil(TEST_SECRET, 3600000L);
    }

    @Test
    void testGenerateAndValidateToken() {
        UserDetails userDetails = new User(
                "recruiter1",
                "password",
                List.of(new SimpleGrantedAuthority("ROLE_RECRUITER"))
        );

        String token = jwtUtil.generateToken(userDetails, 6L);

        assertNotNull(token);
        assertTrue(jwtUtil.validateToken(token, userDetails));
        assertTrue(jwtUtil.validateToken(token));
        assertEquals("recruiter1", jwtUtil.extractUsername(token));
        assertEquals("ROLE_RECRUITER", jwtUtil.extractRole(token));
        assertEquals(6L, jwtUtil.extractUserId(token));
    }

    @Test
    void testAdminTokenContainsAdminRole() {
        UserDetails adminDetails = new User(
                "admin",
                "password",
                List.of(new SimpleGrantedAuthority("ROLE_ADMIN")));

        String token = jwtUtil.generateToken(adminDetails, 1L);

        assertTrue(jwtUtil.validateToken(token, adminDetails));
        assertEquals("ROLE_ADMIN", jwtUtil.extractRole(token));
    }

    @Test
    void rejectsTokensSignedWithAnotherKey() {
        JwtUtil otherKeyUtil = new JwtUtil(
                "another-test-secret-that-is-at-least-32-bytes",
                3600000L);
        UserDetails userDetails = new User(
                "recruiter1",
                "password",
                List.of(new SimpleGrantedAuthority("ROLE_RECRUITER")));
        String token = otherKeyUtil.generateToken(userDetails, 42L);

        assertFalse(jwtUtil.validateToken(token));
    }

    @Test
    void rejectsInvalidSecret() {
        assertThrows(IllegalArgumentException.class, () -> new JwtUtil("too-short", 3600000L));
    }
}
