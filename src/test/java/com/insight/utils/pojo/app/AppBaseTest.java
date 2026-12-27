package com.insight.utils.pojo.app;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * {@link AppBase} 单元测试
 */
class AppBaseTest {

    @Test
    void defaults() {
        var app = new AppBase();
        assertEquals(5L, app.getPermitLife().longValue());
        assertEquals(7200L, app.getTokenLife().longValue());
        assertFalse(app.getVerifySource());
        assertFalse(app.getSigninOne());
        assertFalse(app.getAutoRefresh());
        assertFalse(app.getPlatform());
        assertNull(app.getLimitType());
        assertNull(app.getId());
    }

    @Test
    void nullSafeBooleansAndAccessors() {
        var app = new AppBase();
        app.setVerifySource(true);
        app.setSigninOne(true);
        app.setAutoRefresh(true);
        app.setPlatform(true);
        app.setPermitLife(10L);
        app.setTokenLife(20L);
        app.setLimitType(1);
        app.setId(2L);

        assertTrue(app.getVerifySource());
        assertTrue(app.getSigninOne());
        assertTrue(app.getAutoRefresh());
        assertTrue(app.getPlatform());
        assertEquals(10L, app.getPermitLife().longValue());
        assertEquals(20L, app.getTokenLife().longValue());
        assertEquals(1, app.getLimitType().intValue());
        assertEquals(2L, app.getId().longValue());

        app.setVerifySource(null);
        app.setSigninOne(null);
        app.setAutoRefresh(null);
        app.setPlatform(null);
        app.setPermitLife(null);
        app.setTokenLife(null);
        assertFalse(app.getVerifySource());
        assertFalse(app.getSigninOne());
        assertFalse(app.getAutoRefresh());
        assertFalse(app.getPlatform());
        assertEquals(5L, app.getPermitLife().longValue());
        assertEquals(7200L, app.getTokenLife().longValue());
    }
}
