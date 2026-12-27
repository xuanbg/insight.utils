package com.insight.utils.redis;

import com.insight.utils.DateTime;
import com.insight.utils.Json;
import com.insight.utils.Util;
import com.insight.utils.pojo.base.BusinessException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.mockito.ArgumentCaptor;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.HashSet;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * {@link Generator} 单元测试
 */
class GeneratorTest {
    private LockHandler lockHandler;
    private Generator generator;

    @BeforeEach
    void setUp() {
        TestRedis.reset();
        lockHandler = mock(LockHandler.class);
        when(lockHandler.tryLock(any(LockParam.class))).thenReturn(true);
        generator = new Generator(TestRedis.TEMPLATE, lockHandler);
    }

    @Test
    void initBuildsGarbleSetWhenMissing() {
        var captor = ArgumentCaptor.forClass(String.class);
        verify(TestRedis.VALUE).set(eq("Config:GarbleSet"), captor.capture());

        var set = Json.toMap(captor.getValue());
        assertNotNull(set);
        assertEquals(100, set.size());

        var values = new HashSet<String>();
        for (var i = 0; i < 100; i++) {
            var value = set.get(Util.flushLeft(i, 2));
            assertNotNull(value);
            assertTrue(value.toString().matches("\\d{2}"));
            assertTrue(values.add(value.toString()));
        }

        assertEquals(100, values.size());
    }

    @Test
    void initLoadsExistingGarbleSet() {
        TestRedis.reset();
        var set = new HashMap<String, Object>(128);
        for (var i = 0; i < 100; i++) {
            var value = Util.flushLeft(i, 2);
            set.put(value, value);
        }

        when(TestRedis.VALUE.get("Config:GarbleSet")).thenReturn(Json.toJson(set));
        new Generator(TestRedis.TEMPLATE, lockHandler);

        verify(TestRedis.VALUE, never()).set(eq("Config:GarbleSet"), anyString());
    }

    @Test
    void initRegeneratesIncompleteGarbleSet() {
        TestRedis.reset();
        when(TestRedis.VALUE.get("Config:GarbleSet")).thenReturn("{\"00\":\"00\"}");

        new Generator(TestRedis.TEMPLATE, lockHandler);

        verify(TestRedis.VALUE).set(eq("Config:GarbleSet"), anyString());
    }

    @Test
    void initRegeneratesDuplicateGarbleSet() {
        TestRedis.reset();
        var set = new HashMap<String, Object>(128);
        for (var i = 0; i < 100; i++) {
            set.put(Util.flushLeft(i, 2), "00");
        }

        when(TestRedis.VALUE.get("Config:GarbleSet")).thenReturn(Json.toJson(set));
        new Generator(TestRedis.TEMPLATE, lockHandler);

        verify(TestRedis.VALUE).set(eq("Config:GarbleSet"), anyString());
    }

    @Test
    void initRegeneratesGarbleSetWithWrongKeys() {
        TestRedis.reset();
        var set = new HashMap<String, Object>(128);
        for (var i = 0; i < 99; i++) {
            var value = Util.flushLeft(i, 2);
            set.put(value, value);
        }
        set.put("xx", "99");

        when(TestRedis.VALUE.get("Config:GarbleSet")).thenReturn(Json.toJson(set));
        new Generator(TestRedis.TEMPLATE, lockHandler);

        verify(TestRedis.VALUE).set(eq("Config:GarbleSet"), anyString());
    }

    @Test
    void initRegeneratesMalformedGarbleSet() {
        TestRedis.reset();
        when(TestRedis.VALUE.get("Config:GarbleSet")).thenReturn("{bad json");

        assertDoesNotThrow(() -> new Generator(TestRedis.TEMPLATE, lockHandler));
        verify(TestRedis.VALUE).set(eq("Config:GarbleSet"), anyString());
    }

    @Test
    void invalidArguments() {
        assertBusiness("分组不能为空！", () -> generator.newCode("yyyy#2", null));
        assertBusiness("编码格式不正确！", () -> generator.newCode(null, "g"));

        var formatMessage = "编码格式不正确！需要有且仅有一个 2-8 位流水号段，例如：#4";
        assertBusiness(formatMessage, () -> generator.newCode("yyyy", "g"));
        assertBusiness(formatMessage, () -> generator.newCode("yyyy#", "g"));
        assertBusiness(formatMessage, () -> generator.newCode("yyyy#x", "g"));
        assertBusiness(formatMessage, () -> generator.newCode("yyyy#1", "g"));
        assertBusiness(formatMessage, () -> generator.newCode("yyyy#9", "g"));
        assertBusiness(formatMessage, () -> generator.newCode("yyyy#2#3", "g"));
    }

    @Test
    void newCodeWithoutEncrypt() {
        var year = String.valueOf(LocalDate.now().getYear());

        assertEquals(year + "01", generator.newCode("yyyy#2", "test", false));
        verify(TestRedis.VALUE).set("CodeGroup:test", "1");
        verify(lockHandler).releaseLock(any(LockParam.class));
    }

    @Test
    void newCodeIncrements() {
        when(TestRedis.VALUE.get("CodeGroup:inc")).thenReturn("9");
        var year = String.valueOf(LocalDate.now().getYear());

        assertEquals(year + "10", generator.newCode("yyyy#2", "inc", false));
        verify(TestRedis.VALUE).set("CodeGroup:inc", "10");
    }

    @Test
    void newCodeReplacesDatePlaceholders() {
        var date = DateTime.formatCurrentTime("yyyyMMdd");

        assertEquals(date + "0001", generator.newCode("yyyyMMdd#4", "ORDER", false));
        verify(TestRedis.VALUE).set("CodeGroup:ORDER", "1");
    }

    @Test
    void newCodeInvalidStoredValue() {
        when(TestRedis.VALUE.get("CodeGroup:bad")).thenReturn("abc");
        var year = String.valueOf(LocalDate.now().getYear());

        assertEquals(year + "01", generator.newCode("yyyy#2", "bad", false));
    }

    @Test
    void newCodeWithEncrypt() {
        TestRedis.reset();
        var set = new HashMap<String, Object>(128);
        for (var i = 0; i < 100; i++) {
            set.put(Util.flushLeft(i, 2), Util.flushLeft((i + 1) % 100, 2));
        }

        when(TestRedis.VALUE.get("Config:GarbleSet")).thenReturn(Json.toJson(set));
        generator = new Generator(TestRedis.TEMPLATE, lockHandler);
        when(TestRedis.VALUE.get("CodeGroup:enc")).thenReturn("9");
        var year = String.valueOf(LocalDate.now().getYear());

        assertEquals(year + "11", generator.newCode("yyyy#2", "enc", true));
        verify(TestRedis.VALUE).set("CodeGroup:enc", "10");
    }

    @Test
    void newCodeCounterExhausted() {
        when(TestRedis.VALUE.get("CodeGroup:full")).thenReturn("99");

        assertBusiness("流水号已用尽: CodeGroup:full",
                () -> generator.newCode("yyyy#2", "full", false));
        verify(TestRedis.VALUE, never()).set(eq("CodeGroup:full"), anyString());
        verify(lockHandler).releaseLock(any(LockParam.class));
    }

    @Test
    void newCodeLockFailed() {
        when(lockHandler.tryLock(any(LockParam.class))).thenReturn(false);

        assertBusiness("获取流水号锁失败", () -> generator.newCode("yyyy#2", "test", false));
        verify(lockHandler, never()).releaseLock(any(LockParam.class));
        verify(TestRedis.VALUE, never()).set(eq("CodeGroup:test"), anyString());
    }

    private static void assertBusiness(String message, Executable executable) {
        var exception = assertThrows(BusinessException.class, executable);
        assertEquals(message, exception.getMessage());
    }
}
