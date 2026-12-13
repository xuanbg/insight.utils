package com.insight.utils.pojo.auth;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * {@link TokenData} 单元测试
 */
class TokenDataTest {

    @Test
    void autoRefresh() {
        var token = new TokenData();
        assertFalse(token.getAutoRefresh());

        token.setAutoRefresh(false);
        assertFalse(token.getAutoRefresh());

        token.setAutoRefresh(true);
        assertTrue(token.getAutoRefresh());
    }

    @Test
    void lifeDefaults() {
        var token = new TokenData();
        assertEquals(0L, token.getLife().longValue());
        assertEquals(0L, token.getPermitLife().longValue());

        token.setLife(100L);
        token.setPermitLife(200L);
        assertEquals(100L, token.getLife().longValue());
        assertEquals(200L, token.getPermitLife().longValue());
    }

    @Test
    void permitFuncs() {
        var token = new TokenData();
        assertTrue(token.getPermitFuncs().isEmpty());

        token.setPermitFuncs(List.of("a", "b"));
        assertEquals(List.of("a", "b"), token.getPermitFuncs());
    }

    @Test
    void verify() {
        var token = new TokenData();
        token.setSecret("s");

        assertTrue(token.verify("s"));
        assertFalse(token.verify("x"));
        assertFalse(token.verify(null));
    }

    @Test
    void fingerprintIsMatch() {
        var token = new TokenData();
        token.setFingerprint("fp");

        assertTrue(token.fingerprintIsMatch("fp"));
        assertFalse(token.fingerprintIsMatch("other"));
        assertFalse(token.fingerprintIsMatch(null));
    }

    @Test
    void isHalfLife() {
        var token = new TokenData();
        assertFalse(token.isHalfLife());

        token.setLife(100L);
        assertFalse(token.isHalfLife());

        token.setExpiryTime(LocalDateTime.now().plusSeconds(10));
        assertTrue(token.isHalfLife());

        token.setExpiryTime(LocalDateTime.now().plusSeconds(1000));
        assertFalse(token.isHalfLife());
    }

    @Test
    void isExpiry() {
        var token = new TokenData();
        assertFalse(token.isExpiry());

        token.setExpiryTime(LocalDateTime.now().plusSeconds(10));
        assertFalse(token.isExpiry());

        token.setExpiryTime(LocalDateTime.now().minusSeconds(TokenData.TIME_OUT + 100L));
        assertTrue(token.isExpiry());
    }

    @Test
    void isPermitExpiry() {
        var token = new TokenData();
        assertFalse(token.isPermitExpiry());

        token.setPermitTime(LocalDateTime.now().minusSeconds(400));
        assertFalse(token.isPermitExpiry());

        token.setPermitLife(100L);
        assertTrue(token.isPermitExpiry());

        token.setPermitTime(LocalDateTime.now().plusSeconds(1000));
        assertFalse(token.isPermitExpiry());
    }
}
