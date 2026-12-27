package com.insight.utils.redis;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.redis.core.types.Expiration;

import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * {@link StringOps} 单元测试
 */
class StringOpsTest {

    @BeforeEach
    void setUp() {
        TestRedis.reset();
    }

    @Test
    void get() {
        when(TestRedis.VALUE.get("k")).thenReturn("v");
        assertEquals("v", StringOps.get("k"));
        assertNull(StringOps.get("missing"));
    }

    @Test
    void getTyped() {
        when(TestRedis.VALUE.get("k")).thenReturn("v");
        assertEquals("v", StringOps.get("k", String.class));

        when(TestRedis.VALUE.get("bean")).thenReturn("{\"name\":\"n\"}");
        var bean = StringOps.get("bean", Bean.class);
        assertEquals("n", bean.getName());

        assertNull(StringOps.get("missing", Bean.class));
    }

    @Test
    void set() {
        StringOps.set("k", "v");
        verify(TestRedis.VALUE).set("k", "v");

        StringOps.set("k", Map.of("a", 1));
        verify(TestRedis.VALUE).set("k", "{\"a\":1}");

        StringOps.set("k", "v", 10L);
        verify(TestRedis.VALUE).set("k", "v", Expiration.from(10L, TimeUnit.SECONDS));

        StringOps.set("k", "v", 0L);
        verify(TestRedis.VALUE, org.mockito.Mockito.times(2)).set("k", "v");

        StringOps.set("k", "v", 5L, TimeUnit.MINUTES);
        verify(TestRedis.VALUE).set("k", "v", Expiration.from(5L, TimeUnit.MINUTES));
    }

    @Test
    void setIfAbsent() {
        when(TestRedis.VALUE.setIfAbsent("k", "v")).thenReturn(true);
        assertTrue(StringOps.setIfAbsent("k", "v"));

        when(TestRedis.VALUE.setIfAbsent("k", "v")).thenReturn(null);
        assertFalse(StringOps.setIfAbsent("k", "v"));

        when(TestRedis.VALUE.setIfAbsent("k", "v", Expiration.from(10, TimeUnit.SECONDS)))
                .thenReturn(true);
        assertTrue(StringOps.setIfAbsent("k", "v", 10));

        when(TestRedis.VALUE.setIfAbsent("k", "v", Expiration.from(5, TimeUnit.MINUTES)))
                .thenReturn(false);
        assertFalse(StringOps.setIfAbsent("k", "v", 5, TimeUnit.MINUTES));

        when(TestRedis.VALUE.setIfAbsent("k", "v")).thenReturn(true);
        assertTrue(StringOps.setIfAbsent("k", "v", 0, TimeUnit.SECONDS));
        verify(TestRedis.VALUE, org.mockito.Mockito.atLeastOnce()).setIfAbsent("k", "v");
    }

    @Test
    void setIfPresent() {
        when(TestRedis.VALUE.setIfPresent("k", "v")).thenReturn(true);
        assertTrue(StringOps.setIfPresent("k", "v"));

        when(TestRedis.VALUE.setIfPresent("k", "v")).thenReturn(null);
        assertFalse(StringOps.setIfPresent("k", "v"));

        when(TestRedis.VALUE.setIfPresent("k", "v", Expiration.from(10, TimeUnit.SECONDS)))
                .thenReturn(true);
        assertTrue(StringOps.setIfPresent("k", "v", 10));

        when(TestRedis.VALUE.setIfPresent("k", "v", Expiration.from(5, TimeUnit.MINUTES)))
                .thenReturn(false);
        assertFalse(StringOps.setIfPresent("k", "v", 5, TimeUnit.MINUTES));

        when(TestRedis.VALUE.setIfPresent("k", "v")).thenReturn(true);
        assertTrue(StringOps.setIfPresent("k", "v", 0, TimeUnit.SECONDS));
        verify(TestRedis.VALUE, org.mockito.Mockito.atLeastOnce()).setIfPresent("k", "v");
    }

    @Test
    void increment() {
        when(TestRedis.VALUE.increment("k")).thenReturn(5L);
        assertEquals(5L, StringOps.increment("k").longValue());

        when(TestRedis.VALUE.increment("ttl0")).thenReturn(5L);
        assertEquals(5L, StringOps.increment("ttl0", 0L).longValue());
        verify(TestRedis.VALUE).increment("k");
        verify(TestRedis.VALUE).increment("ttl0");

        when(TestRedis.TEMPLATE.execute(org.mockito.ArgumentMatchers.any(), eq(List.of("ttl")), eq(10L)))
                .thenReturn(3L);
        assertEquals(3L, StringOps.increment("ttl", 10L).longValue());
        verify(TestRedis.TEMPLATE).execute(org.mockito.ArgumentMatchers.any(), eq(List.of("ttl")), eq(10L));
    }

    public static class Bean {
        private String name;

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }
    }
}
