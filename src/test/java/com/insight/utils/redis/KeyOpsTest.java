package com.insight.utils.redis;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.redis.core.script.DefaultRedisScript;

import java.time.Duration;
import java.util.List;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * {@link KeyOps} 单元测试
 */
class KeyOpsTest {

    @BeforeEach
    void setUp() {
        TestRedis.reset();
    }

    @Test
    void hasKey() {
        when(TestRedis.TEMPLATE.hasKey("k")).thenReturn(true);
        assertTrue(KeyOps.hasKey("k"));
    }

    @Test
    void delete() {
        KeyOps.delete("k");
        verify(TestRedis.TEMPLATE).delete("k");
    }

    @Test
    void getExpire() {
        when(TestRedis.TEMPLATE.getExpire("k")).thenReturn(100L);
        assertEquals(100L, KeyOps.getExpire("k"));

        when(TestRedis.TEMPLATE.getExpire("missing")).thenReturn(null);
        assertEquals(-2L, KeyOps.getExpire("missing"));
    }

    @Test
    void setExpire() {
        KeyOps.setExpire("k", 0, TimeUnit.SECONDS);
        verify(TestRedis.TEMPLATE).delete("k");

        KeyOps.setExpire("k", 10, TimeUnit.SECONDS);
        verify(TestRedis.TEMPLATE).expire("k", Duration.ofSeconds(10));
    }

    @Test
    void changeExpire() {
        when(TestRedis.TEMPLATE.getExpire("k")).thenReturn(100L);
        KeyOps.changeExpire("k", 10);
        verify(TestRedis.TEMPLATE).expire("k", Duration.ofSeconds(110));

        KeyOps.changeExpire("k", -200);
        verify(TestRedis.TEMPLATE).delete("k");

        when(TestRedis.TEMPLATE.getExpire("permanent")).thenReturn(-1L);
        KeyOps.changeExpire("permanent", -10);
        verify(TestRedis.TEMPLATE, never()).expire(eq("permanent"), any(Duration.class));
    }

    @Test
    void execute() {
        var script = new DefaultRedisScript<Long>("return 1", Long.class);
        when(TestRedis.TEMPLATE.execute(script, List.of("k"), 10L)).thenReturn(1L);

        assertEquals(1L, KeyOps.execute(script, "k", 10L).longValue());
        verify(TestRedis.TEMPLATE).execute(script, List.of("k"), 10L);
    }
}
