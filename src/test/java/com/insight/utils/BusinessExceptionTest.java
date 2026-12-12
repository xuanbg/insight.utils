package com.insight.utils;

import com.insight.utils.pojo.base.BusinessException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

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
}
