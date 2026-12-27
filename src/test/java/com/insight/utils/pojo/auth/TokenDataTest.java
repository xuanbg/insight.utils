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
    void expiry() {
        var token = new TokenData();
        assertFalse(token.isExpiry());

        // life 为空或 0 时，只要 expiryTime 超过宽限期仍应判定过期
        token.setExpiryTime(LocalDateTime.now().minusSeconds(TokenData.TIME_OUT + 10));
        assertTrue(token.isExpiry());

        token.setLife(0L);
        assertTrue(token.isExpiry());

        // 刚过期但仍在 TIME_OUT 宽限期内
        token.setExpiryTime(LocalDateTime.now().minusSeconds(10));
        assertFalse(token.isExpiry());

        token.setExpiryTime(LocalDateTime.now().plusSeconds(60));
        assertFalse(token.isExpiry());

        token.setExpiryTime(null);
        assertFalse(token.isExpiry());
    }

    @Test
    void halfLife() {
        var token = new TokenData();
        token.setLife(100L);
        token.setExpiryTime(LocalDateTime.now().plusSeconds(20));
        assertTrue(token.isHalfLife());

        token.setExpiryTime(LocalDateTime.now().plusSeconds(80));
        assertFalse(token.isHalfLife());

        token.setExpiryTime(LocalDateTime.now().plusSeconds(20));
        token.setLife(0L);
        assertFalse(token.isHalfLife());

        token.setLife(null);
        assertFalse(token.isHalfLife());

        token.setLife(100L);
        token.setExpiryTime(null);
        assertFalse(token.isHalfLife());
    }

    @Test
    void permitExpiry() {
        var token = new TokenData();
        assertFalse(token.isPermitExpiry());

        token.setPermitLife(100L);
        token.setPermitTime(LocalDateTime.now().minusSeconds(110));
        assertTrue(token.isPermitExpiry());

        token.setPermitTime(LocalDateTime.now().minusSeconds(50));
        assertFalse(token.isPermitExpiry());

        token.setPermitTime(LocalDateTime.now().minusSeconds(110));
        token.setPermitLife(null);
        assertFalse(token.isPermitExpiry());

        token.setPermitLife(0L);
        assertFalse(token.isPermitExpiry());

        token.setPermitTime(null);
        assertFalse(token.isPermitExpiry());
    }

    @Test
    void verifyAndFingerprint() {
        var token = new TokenData();
        token.setSecret("s");
        assertTrue(token.verify("s"));
        assertFalse(token.verify("x"));

        token.setFingerprint("fp");
        assertTrue(token.fingerprintIsMatch("fp"));
        assertFalse(token.fingerprintIsMatch("fp2"));
        assertFalse(token.fingerprintIsMatch(null));
    }

    @Test
    void defaultsAndAccessors() {
        var token = new TokenData();
        assertEquals(0L, token.getLife().longValue());
        assertEquals(0L, token.getPermitLife().longValue());
        assertTrue(token.getPermitFuncs().isEmpty());
        assertFalse(token.getAutoRefresh());
        assertNull(token.getFingerprint());

        token.setAutoRefresh(true);
        assertTrue(token.getAutoRefresh());
        token.setAutoRefresh(null);
        assertFalse(token.getAutoRefresh());

        var funcs = List.of("a", "b");
        token.setPermitFuncs(funcs);
        assertEquals(funcs, token.getPermitFuncs());

        token.setFingerprint("fp");
        token.setTenantName("tenant");
        token.setOrgId(1L);
        token.setOrgName("org");
        token.setAreaCode("010");
        assertEquals("fp", token.getFingerprint());
        assertEquals("tenant", token.getTenantName());
        assertEquals(1L, token.getOrgId());
        assertEquals("org", token.getOrgName());
        assertEquals("010", token.getAreaCode());
    }
}
