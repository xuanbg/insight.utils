package com.insight.utils.redis;

import com.insight.utils.common.ContextHolder;
import org.mockito.Mockito;
import org.springframework.context.ApplicationContext;
import org.springframework.data.redis.core.HashOperations;
import org.springframework.data.redis.core.SetOperations;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.data.redis.core.ZSetOperations;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Redis 测试支撑类，统一注入模拟的 StringRedisTemplate
 */
final class TestRedis {

    static final StringRedisTemplate TEMPLATE = mock(StringRedisTemplate.class);
    static final ValueOperations<String, String> VALUE = mock(ValueOperations.class);
    static final HashOperations<String, Object, Object> HASH = mock(HashOperations.class);
    static final SetOperations<String, String> SET = mock(SetOperations.class);
    static final ZSetOperations<String, String> ZSET = mock(ZSetOperations.class);

    static {
        init();
    }

    static void reset() {
        Mockito.reset(TEMPLATE, VALUE, HASH, SET, ZSET);
        init();
    }

    private static void init() {
        when(TEMPLATE.opsForValue()).thenReturn(VALUE);
        when(TEMPLATE.opsForHash()).thenReturn(HASH);
        when(TEMPLATE.opsForSet()).thenReturn(SET);
        when(TEMPLATE.opsForZSet()).thenReturn(ZSET);

        ApplicationContext context = mock(ApplicationContext.class);
        when(context.getBean(StringRedisTemplate.class)).thenReturn(TEMPLATE);
        when(context.getBean(LockHandler.class)).thenReturn(new LockHandler());
        new ContextHolder().setApplicationContext(context);
    }

    private TestRedis() {
    }
}
