package com.insight.utils;

import org.junit.jupiter.api.Test;
import org.springframework.core.env.Environment;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * {@link EnvUtil} 单元测试
 */
class EnvUtilTest {

    @Test
    void getValue() {
        var environment = mock(Environment.class);
        when(environment.getProperty("app.name")).thenReturn("insight");

        var envUtil = new EnvUtil();
        envUtil.setEnvironment(environment);

        assertEquals("insight", envUtil.getValue("app.name"));
        assertNull(envUtil.getValue("missing"));
    }
}
