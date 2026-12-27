package com.insight.utils;

import com.insight.utils.common.ContextHolder;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationContext;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.mock;

/**
 * {@link ContextHolder} 单元测试
 */
class ContextHolderTest {

    @AfterEach
    void tearDown() {
        ContextHolder.clear();
    }

    @Test
    void context() {
        var context = mock(ApplicationContext.class);
        new ContextHolder().setApplicationContext(context);
        assertSame(context, ContextHolder.getContext());
    }

    @Test
    void clear() {
        var context = mock(ApplicationContext.class);
        new ContextHolder().setApplicationContext(context);
        assertSame(context, ContextHolder.getContext());

        ContextHolder.clear();
        assertNull(ContextHolder.getContext());
    }
}
