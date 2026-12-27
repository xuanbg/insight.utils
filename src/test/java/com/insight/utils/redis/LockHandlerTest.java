package com.insight.utils.redis;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.redis.core.script.DefaultRedisScript;

import java.util.List;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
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
    void tryLockOverloads() {
        var param = new LockParam("k");
        when(TestRedis.VALUE.setIfAbsent(any(), any(), anyLong(), any(TimeUnit.class))).thenReturn(true);

        assertTrue(handler.tryLock(param));
        assertTrue(handler.tryLock(param, 1000));
        assertTrue(handler.tryLock(param, 1000, 10));
        assertTrue(handler.tryLock(param, 1000, 10, 5000));
    }

    @Test
    void releaseLock() {
        var param = new LockParam("k");
        handler.releaseLock(param);

        verify(TestRedis.TEMPLATE).execute(any(DefaultRedisScript.class), anyList(), eq(param.getValue()));
        verify(TestRedis.TEMPLATE).execute(any(DefaultRedisScript.class), eq(List.of("Lock:k")), eq(param.getValue()));
    }
}
