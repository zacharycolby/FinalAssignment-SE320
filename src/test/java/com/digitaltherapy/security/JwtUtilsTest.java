package com.digitaltherapy.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.*;

class JwtUtilsTest {

    private JwtUtils jwtUtils;

    @BeforeEach
    void setup() {
        jwtUtils = new JwtUtils();
        ReflectionTestUtils.setField(jwtUtils, "jwtSecret",
            "myTestSecretKeyForJunitTestingPurposesOnly12345678");
        ReflectionTestUtils.setField(jwtUtils, "jwtExpiration", 86400000L);
        ReflectionTestUtils.setField(jwtUtils, "refreshExpiration", 604800000L);
    }

    @Test
    void generateToken_returnsNonNullToken() {
        String token = jwtUtils.generateToken("testuser");
        assertThat(token).isNotNull().isNotEmpty();
    }

    @Test
    void generateRefreshToken_returnsNonNullToken() {
        String token = jwtUtils.generateRefreshToken("testuser");
        assertThat(token).isNotNull().isNotEmpty();
    }

    @Test
    void getUsernameFromToken_returnsCorrectUsername() {
        String token = jwtUtils.generateToken("testuser");
        assertThat(jwtUtils.getUsernameFromToken(token)).isEqualTo("testuser");
    }

    @Test
    void validateToken_validToken_returnsTrue() {
        String token = jwtUtils.generateToken("testuser");
        assertThat(jwtUtils.validateToken(token)).isTrue();
    }

    @Test
    void validateToken_invalidToken_returnsFalse() {
        assertThat(jwtUtils.validateToken("invalid.token.here")).isFalse();
    }

    @Test
    void validateToken_emptyToken_returnsFalse() {
        assertThat(jwtUtils.validateToken("")).isFalse();
    }

    @Test
    void generateToken_differentUsers_differentTokens() {
        String token1 = jwtUtils.generateToken("user1");
        String token2 = jwtUtils.generateToken("user2");
        assertThat(token1).isNotEqualTo(token2);
    }

    @Test
    void getUsernameFromRefreshToken_returnsCorrectUsername() {
        String token = jwtUtils.generateRefreshToken("refreshuser");
        assertThat(jwtUtils.getUsernameFromToken(token)).isEqualTo("refreshuser");
    }
}
