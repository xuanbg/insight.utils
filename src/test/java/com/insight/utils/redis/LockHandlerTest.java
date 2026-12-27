package com.insight.utils.redis;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.data.redis.core.types.Expiration;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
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
    void tryLockOverloads() {
        var param = new LockParam("k");
        when(TestRedis.VALUE.setIfAbsent(any(), any(), any(Expiration.class))).thenReturn(true);

        assertTrue(handler.tryLock(param));
        assertTrue(handler.tryLock(param, 1000));
        assertTrue(handler.tryLock(param, 1000, 10));
        assertTrue(handler.tryLock(param, 1000, 10, 5000));
    }

    @Test
    void tryLockReturnsFalseWhenTimeout() {
        when(TestRedis.VALUE.setIfAbsent(any(), any(), any(Expiration.class))).thenReturn(false);

        assertFalse(handler.tryLock(new LockParam("k"), 0));
        verify(TestRedis.VALUE).setIfAbsent(eq("Lock:k"), any(), any(Expiration.class));
    }

    @Test
    void tryLockInvalidArguments() {
        assertFalse(handler.tryLock(null));
        assertFalse(handler.tryLock(new LockParam(null)));
        assertFalse(handler.tryLock(new LockParam("")));

        var noValue = new LockParam("k");
        noValue.setValue(null);
        assertFalse(handler.tryLock(noValue));

        assertThrows(IllegalArgumentException.class, () -> handler.tryLock(new LockParam("k"), -1));
        assertThrows(IllegalArgumentException.class, () -> handler.tryLock(new LockParam("k"), 100, 0));
        assertThrows(IllegalArgumentException.class, () -> handler.tryLock(new LockParam("k"), 100, 10, 0));

        verifyNoInteractions(TestRedis.VALUE);
    }

    @Test
    void releaseLock() {
        var param = new LockParam("k");
        handler.releaseLock(param);

        verify(TestRedis.TEMPLATE).execute(any(DefaultRedisScript.class), anyList(), eq(param.getValue()));
        verify(TestRedis.TEMPLATE).execute(any(DefaultRedisScript.class), eq(List.of("Lock:k")), eq(param.getValue()));
    }

    @Test
    void releaseLockIgnoresInvalidParam() {
        handler.releaseLock(null);
        handler.releaseLock(new LockParam(null));
        handler.releaseLock(new LockParam(""));

        var noValue = new LockParam("k");
        noValue.setValue(null);
        handler.releaseLock(noValue);

        var emptyValue = new LockParam("k");
        emptyValue.setValue("");
        handler.releaseLock(emptyValue);

        verify(TestRedis.TEMPLATE, never()).execute(any(DefaultRedisScript.class), anyList(), any());
    }
}
