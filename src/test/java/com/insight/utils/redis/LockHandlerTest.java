package com.insight.utils.redis;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.redis.core.SetSpec;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.data.redis.core.types.Expiration;

import java.util.List;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * {@link LockHandler} 单元测试
 */
class LockHandlerTest {

    private final LockHandler handler = new LockHandler();

    @BeforeEach
    void setUp() {
        TestRedis.reset();
    }

    @Test
    void getLockWithoutValue() {
        var param = new LockParam("k");
        param.setValue(null);
        assertFalse(handler.tryLock(param, 0, 1, 1000));

        param.setValue("");
        assertFalse(handler.tryLock(param, 0, 1, 1000));
    }

    @Test
    void getLockSuccess() {
        var param = new LockParam("k");
        when(TestRedis.VALUE.set(eq("Lock:k"), eq(param.getValue()), any(Consumer.class))).thenReturn(true);

        assertTrue(handler.tryLock(param, 0, 1, 1000));
        verifyLockSpec(1000);
    }

    @Test
    void getLockTimeout() {
        var param = new LockParam("k");
        when(TestRedis.VALUE.set(eq("Lock:k"), eq(param.getValue()), any(Consumer.class))).thenReturn(false);

        assertFalse(handler.tryLock(param, 0, 1, 1000));
    }

    @Test
    void getLockException() {
        var param = new LockParam("k");
        when(TestRedis.VALUE.set(eq("Lock:k"), eq(param.getValue()), any(Consumer.class)))
                .thenThrow(new RuntimeException("boom"));

        assertFalse(handler.tryLock(param, 0, 1, 1000));
    }

    @Test
    void tryLockOverloads() {
        var param = new LockParam("k");
        when(TestRedis.VALUE.set(any(), any(), any(Consumer.class))).thenReturn(true);

        assertTrue(handler.tryLock(param));
        assertTrue(handler.tryLock(param, 1000));
        assertTrue(handler.tryLock(param, 1000, 10));
        assertTrue(handler.tryLock(param, 1000, 10, 5000));
    }

    /**
     * 校验加锁使用的是 SET NX + 毫秒级过期时间
     *
     * @param expire 锁过期时间(毫秒)
     */
    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void verifyLockSpec(int expire) {
        var captor = org.mockito.ArgumentCaptor.forClass(Consumer.class);
        verify(TestRedis.VALUE).set(eq("Lock:k"), any(), captor.capture());

        SetSpec<String, String> spec = mock(SetSpec.class);
        when(spec.ifAbsent()).thenReturn(spec);
        when(spec.expiration(any(Expiration.class))).thenReturn(spec);

        captor.getValue().accept(spec);
        verify(spec).ifAbsent();
        verify(spec).expiration(Expiration.milliseconds(expire));
    }

    @Test
    void releaseLock() {
        var param = new LockParam("k");
        handler.releaseLock(param);

        verify(TestRedis.TEMPLATE).execute(any(DefaultRedisScript.class), anyList(), eq(param.getValue()));
        verify(TestRedis.TEMPLATE).execute(any(DefaultRedisScript.class), eq(List.of("Lock:k")), eq(param.getValue()));
    }
}
