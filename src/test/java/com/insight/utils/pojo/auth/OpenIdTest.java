package com.insight.utils.pojo.auth;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * {@link OpenId} 单元测试
 */
class OpenIdTest {

    @Test
    void gettersAndSetters() {
        var openId = new OpenId();
        assertNull(openId.getAppId());
        assertNull(openId.getOpenId());

        openId.setAppId("app");
        openId.setOpenId("open");
        assertEquals("app", openId.getAppId());
        assertEquals("open", openId.getOpenId());
    }

    @Test
    void matches() {
        var openId = new OpenId("app", "open");
        assertTrue(openId.matches("app"));
        assertFalse(openId.matches("other"));
        assertFalse(openId.matches(null));

        assertFalse(new OpenId(null, "open").matches(null));
        assertFalse(new OpenId(null, "open").matches("app"));
        assertFalse(new OpenId().matches(null));
    }
}
