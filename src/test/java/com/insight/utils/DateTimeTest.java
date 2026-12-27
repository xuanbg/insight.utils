package com.insight.utils;

import com.insight.utils.pojo.base.BusinessException;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;

import static org.junit.jupiter.api.Assertions.*;

/**
 * {@link DateTime} 单元测试
 */
class DateTimeTest {

    @Test
    void formatCurrentDate() {
        assertEquals(LocalDate.now().toString(), DateTime.formatCurrentDate());
    }

    @Test
    void formatCurrentTime() {
        assertTrue(DateTime.formatCurrentTime().matches("\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2}"));
        assertTrue(DateTime.formatCurrentTime("yyyy").matches("\\d{4}"));
    }

    @Test
    void formatDate() {
        assertEquals("2024/01/02", DateTime.formatDate(LocalDate.of(2024, 1, 2), "yyyy/MM/dd"));
    }

    @Test
    void formatDateTime() {
        var time = LocalDateTime.of(2024, 1, 2, 3, 4, 5);
        assertEquals("2024-01-02 03:04", DateTime.formatDateTime(time, "yyyy-MM-dd HH:mm"));
        assertEquals("2024-01-02 03:04:05", DateTime.formatDateTime("2024-01-02 03:04:05"));
    }

    @Test
    void getDateAndTime() {
        assertEquals(LocalDate.now().plusDays(3), DateTime.getDate(3));
        var expected = LocalDateTime.now().plusSeconds(60);
        var actual = DateTime.getTime(60);
        assertTrue(Math.abs(java.time.Duration.between(expected, actual).getSeconds()) <= 2);
    }

    @Test
    void parseDate() {
        assertEquals(LocalDate.of(2024, 1, 2), DateTime.parseDate("2024-01-02"));
        assertEquals(LocalDate.of(2024, 1, 2), DateTime.parseDate("2024/01/02", "yyyy/MM/dd"));
        assertEquals(LocalDate.of(2024, 1, 2), DateTime.autoParseDate("2024-01-02"));
    }

    @Test
    void parseDateTime() {
        var expected = LocalDateTime.of(2024, 1, 2, 3, 4, 5);
        assertEquals(expected, DateTime.parseDateTime("2024-01-02 03:04:05"));
        assertEquals(expected, DateTime.parseDateTime("2024/01/02 03:04:05", "yyyy/MM/dd HH:mm:ss"));
    }

    @Test
    void autoParseDateTime() {
        assertEquals(LocalDate.of(2024, 1, 2).atStartOfDay(), DateTime.autoParseDateTime("2024/1/2"));
        assertEquals(LocalDate.of(2024, 1, 2).atStartOfDay(), DateTime.autoParseDateTime("20240102"));
        assertEquals(LocalDate.of(2024, 1, 2).atTime(3, 4), DateTime.autoParseDateTime("2024-01-02 03:04"));
        assertEquals(LocalDateTime.of(2024, 1, 2, 12, 30, 45), DateTime.autoParseDateTime("20240102123045"));
        assertEquals(2024, DateTime.autoParseDateTime("2024").getYear());
        assertEquals(1, DateTime.autoParseDateTime("2024").getDayOfMonth());

        assertThrows(BusinessException.class, () -> DateTime.autoParseDateTime(null));
        assertThrows(BusinessException.class, () -> DateTime.autoParseDateTime(""));
        assertThrows(BusinessException.class, () -> DateTime.autoParseDateTime("abc"));
        assertThrows(BusinessException.class, () -> DateTime.autoParseDateTime("2024-13-40"));
    }

    @Test
    void getWeeksOfYeay() {
        // 2024-01-01 为周一，第1周从当天开始
        assertEquals(LocalDate.of(2024, 1, 1), DateTime.getWeeksOfYeay("2024", 1));
        assertEquals(LocalDate.of(2024, 1, 8), DateTime.getWeeksOfYeay("2024", 2));

        // 2023-01-01 为周日，第1周为 2022-12-26 ~ 2023-01-01
        assertEquals(LocalDate.of(2022, 12, 26), DateTime.getWeeksOfYeay("2023", 1));
        assertEquals(LocalDate.of(2023, 1, 2), DateTime.getWeeksOfYeay("2023", 2));

        // 2022-01-01 为周六，第1周为 2021-12-27 ~ 2022-01-02
        assertEquals(LocalDate.of(2021, 12, 27), DateTime.getWeeksOfYeay("2022", 1));

        assertThrows(BusinessException.class, () -> DateTime.getWeeksOfYeay(null, 1));
        assertThrows(BusinessException.class, () -> DateTime.getWeeksOfYeay("", 1));
        assertThrows(BusinessException.class, () -> DateTime.getWeeksOfYeay("2024", null));
        assertThrows(BusinessException.class, () -> DateTime.getWeeksOfYeay("2024", 0));
        assertThrows(BusinessException.class, () -> DateTime.getWeeksOfYeay("2024", -1));
        assertThrows(BusinessException.class, () -> DateTime.getWeeksOfYeay("abc", 1));
        assertThrows(BusinessException.class, () -> DateTime.getWeeksOfYeay("0", 1));
        assertThrows(BusinessException.class, () -> DateTime.getWeeksOfYeay("10000", 1));
    }

    @Test
    void getWeek() {
        assertTrue(DateTime.getWeek() >= 0 && DateTime.getWeek() <= 6);
        assertEquals(0, DateTime.getWeek(LocalDate.of(2024, 1, 7)));
        assertEquals(6, DateTime.getWeek(LocalDate.of(2024, 1, 6)));
        assertEquals(0, DateTime.getWeek(LocalDateTime.of(2024, 1, 7, 8, 0)));
    }

    @Test
    void getCurrentMonthDays() {
        assertEquals(YearMonth.now().lengthOfMonth(), DateTime.getCurrentMonthDays());
    }

    @Test
    void getDiff() {
        var start = LocalDate.of(2024, 1, 1);
        var end = LocalDate.of(2024, 1, 15);
        assertEquals(14L, DateTime.getDiffDays(start, end));
        assertEquals(2L, DateTime.getDiffWeeks(start, end).longValue());

        var startTime = LocalDateTime.of(2024, 1, 1, 0, 0, 0);
        assertEquals(90L, DateTime.getDifference(startTime, startTime.plusSeconds(90)));
    }

    @Test
    void getRemainSeconds() {
        var remain = DateTime.getRemainSeconds(LocalDateTime.now().plusSeconds(60));
        assertTrue(remain >= 58 && remain <= 60);
    }
}
