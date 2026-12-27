package com.insight.utils;

import com.insight.utils.pojo.base.BusinessException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

/**
 * {@link BusinessException} 单元测试
 */
class BusinessExceptionTest {

    @Test
    void messageConstructor() {
        var ex = new BusinessException("boom");
        assertEquals(400, ex.getCode());
        assertEquals("boom", ex.getMessage());
    }

    @Test
    void codeConstructor() {
        var ex = new BusinessException(500, "boom");
        assertEquals(500, ex.getCode());
        assertEquals("boom", ex.getMessage());
    }

    @Test
    void causeConstructors() {
        var cause = new IllegalStateException("root");
        var ex = new BusinessException("boom", cause);
        assertEquals(400, ex.getCode());
        assertEquals("boom", ex.getMessage());
        assertSame(cause, ex.getCause());

        var coded = new BusinessException(500, "boom", cause);
        assertEquals(500, coded.getCode());
        assertEquals("boom", coded.getMessage());
        assertSame(cause, coded.getCause());
    }
}
