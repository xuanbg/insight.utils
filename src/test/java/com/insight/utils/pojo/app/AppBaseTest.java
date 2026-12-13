package com.insight.utils.pojo.app;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * {@link AppBase} 单元测试
 */
class AppBaseTest {

    @Test
    void platform() {
        var app = new AppBase();
        assertFalse(app.getPlatform());

        app.setPlatform(false);
        assertFalse(app.getPlatform());

        app.setPlatform(true);
        assertTrue(app.getPlatform());
    }

    @Test
    void booleanFlags() {
        var app = new AppBase();
        assertFalse(app.getAutoRefresh());
        assertFalse(app.getSigninOne());
        assertFalse(app.getVerifySource());

        app.setAutoRefresh(true);
        app.setSigninOne(true);
        app.setVerifySource(true);
        assertTrue(app.getAutoRefresh());
        assertTrue(app.getSigninOne());
        assertTrue(app.getVerifySource());
    }
}
