package com.insight.utils.redis;

import com.insight.utils.pojo.base.BusinessException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.springframework.data.redis.core.types.Expiration;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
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
        assertBusiness("分组不能为空！", () -> Generator.newCode("yyyy#2", null));
        assertBusiness("编码格式不正确！", () -> Generator.newCode(null, "g"));

        var formatMessage = "编码格式不正确！需要有且仅有一个 2-8 位流水号段，例如：#4";
        assertBusiness(formatMessage, () -> Generator.newCode("yyyy", "g"));
        assertBusiness(formatMessage, () -> Generator.newCode("yyyy#", "g"));
        assertBusiness(formatMessage, () -> Generator.newCode("yyyy#x", "g"));
        assertBusiness(formatMessage, () -> Generator.newCode("yyyy#1", "g"));
        assertBusiness(formatMessage, () -> Generator.newCode("yyyy#9", "g"));
        assertBusiness(formatMessage, () -> Generator.newCode("yyyy#2#3", "g"));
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
        when(TestRedis.VALUE.setIfAbsent(anyString(), anyString(), any(Expiration.class)))
                .thenReturn(true);
        when(TestRedis.TEMPLATE.execute(any(), any(), any())).thenReturn(1L);
    }

    private static void assertBusiness(String message, Executable executable) {
        var exception = assertThrows(BusinessException.class, executable);
        assertEquals(message, exception.getMessage());
    }
}
