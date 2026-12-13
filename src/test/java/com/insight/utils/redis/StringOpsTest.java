package com.insight.utils.redis;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.data.redis.core.SetSpec;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.data.redis.core.types.Expiration;

import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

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

        when(TestRedis.VALUE.set(eq("k"), eq("v"), any(Consumer.class))).thenReturn(true);
        assertTrue(StringOps.setIfAbsent("k", "v", 10));
        var spec = captureSetSpec();
        verify(spec).ifAbsent();
        verify(spec, never()).ifPresent();
        verify(spec).expiration(Expiration.from(10, TimeUnit.SECONDS));

        when(TestRedis.VALUE.set(eq("k"), eq("v"), any(Consumer.class))).thenReturn(false);
        assertFalse(StringOps.setIfAbsent("k", "v", 5, TimeUnit.MINUTES));
        var spec2 = captureSetSpec();
        verify(spec2).ifAbsent();
        verify(spec2).expiration(Expiration.from(5, TimeUnit.MINUTES));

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

        when(TestRedis.VALUE.set(eq("k"), eq("v"), any(Consumer.class))).thenReturn(true);
        assertTrue(StringOps.setIfPresent("k", "v", 10));
        var spec = captureSetSpec();
        verify(spec).ifPresent();
        verify(spec, never()).ifAbsent();
        verify(spec).expiration(Expiration.from(10, TimeUnit.SECONDS));

        when(TestRedis.VALUE.set(eq("k"), eq("v"), any(Consumer.class))).thenReturn(false);
        assertFalse(StringOps.setIfPresent("k", "v", 5, TimeUnit.MINUTES));
        var spec2 = captureSetSpec();
        verify(spec2).ifPresent();
        verify(spec2).expiration(Expiration.from(5, TimeUnit.MINUTES));

        when(TestRedis.VALUE.setIfPresent("k", "v")).thenReturn(true);
        assertTrue(StringOps.setIfPresent("k", "v", 0, TimeUnit.SECONDS));
        verify(TestRedis.VALUE, org.mockito.Mockito.atLeastOnce()).setIfPresent("k", "v");
    }

    /**
     * 捕获并执行条件写操作传入的 SetSpec
     *
     * @return 模拟的 SetSpec
     */
    @SuppressWarnings({"unchecked", "rawtypes"})
    private static SetSpec<String, String> captureSetSpec() {
        var captor = ArgumentCaptor.forClass(Consumer.class);
        verify(TestRedis.VALUE, atLeastOnce()).set(eq("k"), eq("v"), captor.capture());

        SetSpec<String, String> spec = mock(SetSpec.class);
        when(spec.ifAbsent()).thenReturn(spec);
        when(spec.ifPresent()).thenReturn(spec);
        when(spec.expiration(any(Expiration.class))).thenReturn(spec);

        captor.getValue().accept(spec);
        return spec;
    }

    @Test
    void increment() {
        when(TestRedis.VALUE.increment("k")).thenReturn(5L);
        assertEquals(5L, StringOps.increment("k").longValue());
    }

    @Test
    void incrementWithTtl() {
        when(TestRedis.TEMPLATE.execute(any(DefaultRedisScript.class), eq(List.of("k")), eq(60L)))
                .thenReturn(1L);

        assertEquals(1L, StringOps.increment("k", 60L).longValue());

        var captor = ArgumentCaptor.forClass(DefaultRedisScript.class);
        verify(TestRedis.TEMPLATE).execute(captor.capture(), eq(List.of("k")), eq(60L));

        var script = captor.getValue().getScriptAsString();
        assertTrue(script.contains("incr"));
        assertTrue(script.contains("expire"));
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
