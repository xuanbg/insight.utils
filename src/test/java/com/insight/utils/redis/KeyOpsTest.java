package com.insight.utils.redis;

import com.insight.utils.common.ContextHolder;
import com.insight.utils.pojo.base.BusinessException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationContext;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.data.redis.core.types.Expiration;

import java.util.List;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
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

    @AfterEach
    void tearDown() {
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

        KeyOps.setExpire("k", -1, TimeUnit.SECONDS);
        verify(TestRedis.TEMPLATE, org.mockito.Mockito.times(2)).delete("k");

        KeyOps.setExpire("k", 10, TimeUnit.SECONDS);
        verify(TestRedis.TEMPLATE).expire("k", Expiration.from(10, TimeUnit.SECONDS));
    }

    @Test
    void changeExpire() {
        when(TestRedis.TEMPLATE.getExpire("k")).thenReturn(100L);
        KeyOps.changeExpire("k", 10);
        verify(TestRedis.TEMPLATE).expire("k", Expiration.from(110, TimeUnit.SECONDS));

        KeyOps.changeExpire("k", -200);
        verify(TestRedis.TEMPLATE).delete("k");

        when(TestRedis.TEMPLATE.getExpire("permanent")).thenReturn(-1L);
        KeyOps.changeExpire("permanent", -10);
        verify(TestRedis.TEMPLATE, never()).expire(eq("permanent"), any(Expiration.class));
    }

    @Test
    void execute() {
        var script = new DefaultRedisScript<>("return 1", Long.class);
        var keys = List.of("k");
        when(TestRedis.TEMPLATE.execute(script, keys, "a", "b")).thenReturn(1L);

        assertEquals(1L, KeyOps.execute(script, keys, "a", "b"));
        verify(TestRedis.TEMPLATE).execute(script, keys, "a", "b");
    }

    @Test
    void reloadsRedisWhenContextChanges() {
        when(TestRedis.TEMPLATE.hasKey("old")).thenReturn(true);
        assertTrue(KeyOps.hasKey("old"));

        var template = mock(StringRedisTemplate.class);
        when(template.hasKey("new")).thenReturn(true);
        var context = mock(ApplicationContext.class);
        when(context.getBean(StringRedisTemplate.class)).thenReturn(template);
        new ContextHolder().setApplicationContext(context);

        assertTrue(KeyOps.hasKey("new"));
        verify(template).hasKey("new");
        verify(TestRedis.TEMPLATE, never()).hasKey("new");
    }

    @Test
    void throwsWhenContextCleared() {
        ContextHolder.clear();

        var exception = assertThrows(BusinessException.class, () -> KeyOps.hasKey("k"));
        assertEquals("Spring ApplicationContext 尚未初始化", exception.getMessage());
    }
}
