package com.insight.utils;

import com.insight.utils.http.HttpClient;
import com.insight.utils.pojo.base.BusinessException;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.mockStatic;

/**
 * {@link WechatHelper} 单元测试
 */
class WechatHelperTest {

    @Test
    void getUserInfo() {
        var tokenJson = "{\"openid\":\"openid-1\",\"access_token\":\"token-1\"}";
        var userJson = "{\"openid\":\"openid-1\",\"nickname\":\"nick\",\"city\":\"hz\"}";

        try (MockedStatic<HttpClient> mocked = mockStatic(HttpClient.class)) {
            mocked.when(() -> HttpClient.get(anyString(), isNull(), eq("utf-8")))
                    .thenReturn(tokenJson, userJson);

            var user = WechatHelper.getUserInfo("code", "app", "secret");
            assertNotNull(user);
            assertEquals("openid-1", user.getOpenid());
            assertEquals("nick", user.getNickname());
            assertEquals("hz", user.getCity());
        }
    }

    @Test
    void tokenFailure() {
        try (MockedStatic<HttpClient> mocked = mockStatic(HttpClient.class)) {
            mocked.when(() -> HttpClient.get(anyString(), isNull(), eq("utf-8")))
                    .thenReturn("{\"errcode\":40013}");

            var ex = assertThrows(BusinessException.class,
                    () -> WechatHelper.getUserInfo("code", "app", "secret"));
            assertTrue(ex.getMessage().contains("40013"));
        }
    }

    @Test
    void userFailure() {
        var tokenJson = "{\"openid\":\"openid-1\",\"access_token\":\"token-1\"}";

        try (MockedStatic<HttpClient> mocked = mockStatic(HttpClient.class)) {
            mocked.when(() -> HttpClient.get(anyString(), isNull(), eq("utf-8")))
                    .thenReturn(tokenJson, "{\"errcode\":40003}");

            var ex = assertThrows(BusinessException.class,
                    () -> WechatHelper.getUserInfo("code", "app", "secret"));
            assertTrue(ex.getMessage().contains("40003"));
        }
    }
}
