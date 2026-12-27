package com.insight.utils;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.NoSuchAlgorithmException;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

/**
 * {@link Util} 单元测试
 */
class UtilTest {

    @TempDir
    Path tempDir;

    @Test
    void cleanRichText() {
        assertNull(Util.cleanRichText(null));
        assertEquals("", Util.cleanRichText(""));
        assertEquals("hello", Util.cleanRichText("<p><b>hello</b></p>"));
    }

    @Test
    void rich2Text() {
        assertNull(Util.rich2Text(null));
        assertNull(Util.rich2Text(""));

        var html = Util.rich2Text("<h1>标题</h1><p>内容</p>");
        assertTrue(html.contains("<b>标题</b>"));
        assertTrue(html.contains("内容"));

        var emphasis = Util.rich2Text("<span style=\"font-emphasize:dot\">x</span>");
        assertTrue(emphasis.contains("text-emphasis: dot black"));

        var underline = Util.rich2Text("<span style=\"text-decoration:underline\">y</span>");
        assertTrue(underline.contains("text-decoration: underline"));

        var plainSpan = Util.rich2Text("<span>z</span>");
        assertTrue(plainSpan.contains("z"));
    }

    @Test
    void getFileSize() throws IOException {
        var file = tempDir.resolve("size.txt");
        Files.writeString(file, "abc");
        assertEquals(3L, Util.getFileSize(file.toString()).longValue());
        assertEquals(0L, Util.getFileSize(tempDir.resolve("missing.txt").toString()).longValue());
    }

    @Test
    void getFileHash() throws IOException, NoSuchAlgorithmException {
        var file = tempDir.resolve("hash.txt");
        Files.writeString(file, "abc", StandardCharsets.UTF_8);
        assertEquals("900150983cd24fb0d6963f7d28e17f72", Util.getFileHash(file.toString()));
    }

    @Test
    void uuid() {
        var uuid = Util.uuid();
        assertEquals(32, uuid.length());
        assertFalse(uuid.contains("-"));
        assertNotEquals(uuid, Util.uuid());
    }

    @Test
    void getMatcher() {
        assertEquals("123", Util.getMatcher("(\\d+)", "a123b", 1));
        assertNull(Util.getMatcher("(\\d+)", "abc", 1));
    }

    @Test
    void getMinAndMax() {
        assertEquals(1, Util.getMin(3, 1, 2).intValue());
        assertEquals(3, Util.getMax(3, 1, 2).intValue());
        assertEquals(1, Util.getMin(new int[]{3, 1, 2}).intValue());
        assertEquals(3, Util.getMax(new int[]{3, 1, 2}).intValue());
    }

    @Test
    void zeroPositiveNegative() {
        assertTrue(Util.isZero(null));
        assertTrue(Util.isZero(BigDecimal.ZERO));
        assertTrue(Util.isZero(new BigDecimal("0.00")));
        assertFalse(Util.isZero(BigDecimal.ONE));

        assertFalse(Util.isPositive(null));
        assertTrue(Util.isPositive(BigDecimal.ONE));
        assertFalse(Util.isPositive(BigDecimal.ZERO));

        assertFalse(Util.isNegative(null));
        assertTrue(Util.isNegative(BigDecimal.ONE.negate()));
        assertFalse(Util.isNegative(BigDecimal.ZERO));
    }

    @Test
    void getRandom() {
        assertEquals(0, Util.getRandom(0));
        for (var i = 0; i < 100; i++) {
            var value = Util.getRandom(5);
            assertTrue(value >= 0 && value <= 5);
        }

        assertTrue(Util.getRandom(Integer.MAX_VALUE) >= 0);
        assertThrows(IllegalArgumentException.class, () -> Util.getRandom(-1));
    }

    @Test
    void randomString() {
        assertTrue(Util.randomString(1).matches("\\d"));
        assertTrue(Util.randomString(5).matches("\\d{5}"));
        assertTrue(Util.randomString(8).matches("\\d{8}"));

        assertThrows(IllegalArgumentException.class, () -> Util.randomString(null));
        assertThrows(IllegalArgumentException.class, () -> Util.randomString(0));
        assertThrows(IllegalArgumentException.class, () -> Util.randomString(9));
    }

    @Test
    void objectToMap() throws IllegalAccessException {
        var map = Util.objectToMap(new Sample("n", 1));
        assertEquals(2, map.size());
        assertEquals("n", map.get("name"));
        assertEquals("1", map.get("age"));
    }

    @Test
    void convertAmountToCn() {
        assertEquals("零元整", Util.convertAmountToCn(0L));
        assertEquals("壹元整", Util.convertAmountToCn(100L));
        assertEquals("壹元贰角叁分", Util.convertAmountToCn(123L));
        assertEquals("(负)壹元整", Util.convertAmountToCn(-100L));
        assertEquals("壹元贰角整", Util.convertAmountToCn(120L, 0));
        assertEquals("壹元贰角", Util.convertAmountToCn(120L, 1));
        assertEquals("不支持万亿及更高金额", Util.convertAmountToCn(100_000_000_000_000L));
        assertEquals("不支持万亿及更高金额", Util.convertAmountToCn(-100_000_000_000_000L));
        assertEquals("不支持万亿及更高金额", Util.convertAmountToCn(Long.MIN_VALUE));

        assertEquals("壹元贰角叁分", Util.convertAmountToCn(new BigDecimal("1.23")));
        assertEquals("壹元整", Util.convertAmountToCn(new BigDecimal("1.00")));
        assertEquals("壹分", Util.convertAmountToCn(new BigDecimal("0.01")));
    }

    @Test
    void flushLeft() {
        assertEquals("005", Util.flushLeft(5, 3));
        assertEquals("12345", Util.flushLeft(12345, 3));
    }

    @Test
    void camelAndUnderScore() {
        assertEquals("user_name", Util.camelToUnderScore("userName"));
        assertEquals("userName", Util.underScoreToCamel("user_name"));
        assertEquals("userName", Util.underScoreToCamel("USER_NAME"));
        assertEquals("abc", Util.camelToUnderScore("abc"));
    }

    @Test
    void hexConvert() {
        assertArrayEquals(new byte[]{10, -1}, Util.hexStringToByteArray("0AFF"));
        assertEquals("0AFF", Util.byteArrayToHexString(new byte[]{10, -1}));
        assertEquals("00", Util.byteArrayToHexString(new byte[]{0}));
    }

    @Test
    void getCharCount() {
        assertEquals(2, Util.getCharCount("a,b,c", ','));
        assertEquals(0, Util.getCharCount("abc", ','));
    }

    @Test
    void toIntList() {
        assertEquals(List.of(1, 2, 3), Util.toIntList("1, 2,,3"));
        assertTrue(Util.toIntList(null).isEmpty());
        assertTrue(Util.toIntList("").isEmpty());
    }

    @Test
    void toLongList() {
        assertEquals(List.of(1L, 2L, 3L), Util.toLongList("1, 2,,3"));
        assertTrue(Util.toLongList(null).isEmpty());
        assertTrue(Util.toLongList("").isEmpty());
    }

    @Test
    void toStringList() {
        assertEquals(List.of("a", "b"), Util.toStringList("a,b"));
        assertEquals(List.of("a", "b"), Util.toStringList("a|b", "\\|"));
        assertTrue(Util.toStringList(null).isEmpty());
        assertTrue(Util.toStringList(null, ",").isEmpty());
    }

    @Test
    void splitList() {
        assertEquals(List.of(List.of(1, 2), List.of(3, 4), List.of(5)),
                Util.splitList(Arrays.asList(1, 2, 3, 4, 5), 2));
        assertNull(Util.splitList(null, 2));
        assertThrows(IllegalArgumentException.class, () -> Util.splitList(List.of(1), 0));
        assertThrows(IllegalArgumentException.class, () -> Util.splitList(List.of(1), null));
    }

    @Test
    void isDuplicate() {
        var list = List.of("a", "b");
        assertTrue(Util.isDuplicate(list, list));
        assertTrue(Util.isDuplicate(List.of("a"), List.of("a")));
        assertFalse(Util.isDuplicate(null, List.of("a")));
        assertFalse(Util.isDuplicate(List.of("a"), List.of("b")));
    }

    @Test
    void equalIgnoreOrder() {
        var list = List.of(1, 2);
        assertTrue(Util.equalIgnoreOrder(list, list));
        assertTrue(Util.equalIgnoreOrder(List.of(1, 2, 2), List.of(2, 1, 2)));
        assertFalse(Util.equalIgnoreOrder(List.of(1), List.of(1, 2)));
        assertFalse(Util.equalIgnoreOrder(null, List.of(1)));
    }

    @Test
    void fix() {
        var map = Util.fix("a=1&b=2&c", "&");
        assertEquals(Map.of("a", "1", "b", "2"), map);

        var valueWithEquals = Util.fix("token=a=b&sign=c", "&");
        assertEquals("a=b", valueWithEquals.get("token"));
        assertEquals("c", valueWithEquals.get("sign"));

        var regexDelimiter = Util.fix("a=1|b=2", "|");
        assertEquals("1", regexDelimiter.get("a"));
        assertEquals("2", regexDelimiter.get("b"));

        assertTrue(Util.fix("", "&").isEmpty());
        assertTrue(Util.fix(null, "&").isEmpty());
        assertTrue(Util.fix("a=1", null).isEmpty());
    }

    @Test
    void stringEmpty() {
        assertTrue(Util.isEmpty((String) null));
        assertTrue(Util.isEmpty(""));
        assertFalse(Util.isEmpty("a"));
        assertFalse(Util.isNotEmpty((String) null));
        assertFalse(Util.isNotEmpty(""));
        assertTrue(Util.isNotEmpty("a"));
    }

    @Test
    void listEmpty() {
        assertTrue(Util.isEmpty((List<String>) null));
        assertTrue(Util.isEmpty(List.of()));
        assertTrue(Util.isEmpty(Collections.singletonList((String) null)));
        assertFalse(Util.isEmpty(Arrays.asList("a", null)));

        assertFalse(Util.isNotEmpty((List<String>) null));
        assertFalse(Util.isNotEmpty(List.of()));
        assertTrue(Util.isNotEmpty(Arrays.asList("a", null)));
        assertTrue(Util.isNotEmpty(List.of("a")));

        assertTrue(Util.hasAnyEmpty(null));
        assertTrue(Util.hasAnyEmpty(List.of()));
        assertTrue(Util.hasAnyEmpty(Arrays.asList("a", null)));
        assertFalse(Util.hasAnyEmpty(List.of("a")));
    }

    @Test
    void generateMap() {
        var map = Util.generateMap("k", "v");
        assertEquals(1, map.size());
        assertEquals("v", map.get("k"));
    }

    @Test
    void digest() {
        assertEquals("900150983cd24fb0d6963f7d28e17f72", Util.md5("abc"));
        assertEquals("-", Util.md5(null));
        assertEquals("-", Util.md5(""));
        assertEquals("ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad", Util.sha("abc"));
        assertEquals("a9993e364706816aba3e25717850c26c9cd0d89d", Util.sha1("abc"));
    }

    static class Sample {
        private final String name;
        private final int age;
        private final String empty = null;

        Sample(String name, int age) {
            this.name = name;
            this.age = age;
        }
    }
}
