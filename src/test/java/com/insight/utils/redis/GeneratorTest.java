package com.insight.utils.redis;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

/**
 * {@link Generator} 单元测试
 */
class GeneratorTest {

    @BeforeEach
    void setUp() {
        TestRedis.reset();
    }

    @Test
    void invalidArguments() {
        assertEquals("分组不能为空！", Generator.newCode("yyyy#2", null));
        assertEquals("编码格式不正确！", Generator.newCode(null, "g"));
        assertEquals("编码格式不正确！需要有流水号段，例如：#4", Generator.newCode("yyyy", "g"));
        assertEquals("编码格式不正确！流水号位必须为数字", Generator.newCode("yyyy#", "g"));
        assertEquals("编码格式不正确！流水号位必须为数字", Generator.newCode("yyyy#x", "g"));
        assertEquals("编码格式不正确！流水号只允许2-8位", Generator.newCode("yyyy#1", "g"));
        assertEquals("编码格式不正确！流水号只允许2-8位", Generator.newCode("yyyy#9", "g"));
    }

    @Test
    void newCodeWithoutEncrypt() {
        stubLock();
        var year = String.valueOf(LocalDate.now().getYear());

        assertEquals(year + "01", Generator.newCode("yyyy#2", "test", false));
    }

    @Test
    void newCodeIncrements() {
        stubLock();
        when(TestRedis.VALUE.get("CodeGroup:inc")).thenReturn("9");
        var year = String.valueOf(LocalDate.now().getYear());

        assertEquals(year + "10", Generator.newCode("yyyy#2", "inc", false));
    }

    @Test
    void newCodeInvalidStoredValue() {
        stubLock();
        when(TestRedis.VALUE.get("CodeGroup:bad")).thenReturn("abc");
        var year = String.valueOf(LocalDate.now().getYear());

        assertEquals(year + "01", Generator.newCode("yyyy#2", "bad", false));
    }

    @Test
    void newCodeWithEncrypt() {
        stubLock();
        var year = String.valueOf(LocalDate.now().getYear());

        var code = Generator.newCode("yyyy#4", "enc", true);
        assertTrue(code.matches(year + "\\d{4}"));
    }

    private static void stubLock() {
        when(TestRedis.VALUE.setIfAbsent(anyString(), anyString(), anyLong(), any(TimeUnit.class)))
                .thenReturn(true);
        when(TestRedis.TEMPLATE.execute(any(), any(), any())).thenReturn(1L);
    }
}
