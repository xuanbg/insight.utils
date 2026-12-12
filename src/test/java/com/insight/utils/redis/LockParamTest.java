package com.insight.utils.redis;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * {@link LockParam} 单元测试
 */
class LockParamTest {

    @Test
    void constructor() {
        var param = new LockParam("key");
        assertEquals("key", param.getKey());
        assertNotNull(param.getValue());
        assertEquals(36, param.getValue().length());
    }

    @Test
    void value() {
        var param = new LockParam("key");
        var first = param.getValue();
        assertNotEquals(first, new LockParam("key").getValue());

        param.setValue("v");
        assertEquals("v", param.getValue());
    }
}
