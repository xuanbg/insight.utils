package com.insight.utils;

import com.insight.utils.common.ContextHolder;
import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationContext;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.mock;

/**
 * {@link ContextHolder} 单元测试
 */
class ContextHolderTest {

    @Test
    void context() {
        var context = mock(ApplicationContext.class);
        new ContextHolder().setApplicationContext(context);
        assertSame(context, ContextHolder.getContext());
    }
}
