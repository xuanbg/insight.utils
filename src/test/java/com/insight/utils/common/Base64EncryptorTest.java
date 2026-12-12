package com.insight.utils.common;

import com.insight.utils.pojo.base.BusinessException;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * {@link Base64Encryptor} 单元测试
 */
class Base64EncryptorTest {

    @Test
    void encodeString() {
        assertNull(Base64Encryptor.encode((String) null));
        assertNull(Base64Encryptor.encode(""));
        assertEquals("YWJj", Base64Encryptor.encode("abc"));
        assertEquals("5Lit5paH", Base64Encryptor.encode("中文"));
    }

    @Test
    void encodeBytes() {
        assertNull(Base64Encryptor.encode((byte[]) null));
        assertNull(Base64Encryptor.encode(new byte[0]));
        assertEquals("YWJj", Base64Encryptor.encode("abc".getBytes(StandardCharsets.UTF_8)));
    }

    @Test
    void decode() {
        assertNull(Base64Encryptor.decodeToString(null));
        assertNull(Base64Encryptor.decodeToString(""));
        assertEquals("abc", Base64Encryptor.decodeToString("YWJj"));
        assertEquals("中文", Base64Encryptor.decodeToString("5Lit5paH"));

        assertNull(Base64Encryptor.decode(null));
        assertNull(Base64Encryptor.decode(""));
        assertArrayEquals("abc".getBytes(StandardCharsets.UTF_8), Base64Encryptor.decode("YWJj"));
    }

    @Test
    void url() {
        assertNull(Base64Encryptor.encodeUrl(null));
        assertNull(Base64Encryptor.encodeUrl(""));

        var encoded = Base64Encryptor.encodeUrl("https://a.b/c?d=e");
        assertEquals("https://a.b/c?d=e", Base64Encryptor.decodeUrl(encoded));

        assertNull(Base64Encryptor.decodeUrl(null));
        assertNull(Base64Encryptor.decodeUrl(""));
    }

    @Test
    void mime() {
        assertNull(Base64Encryptor.encodeMime(null));
        assertNull(Base64Encryptor.encodeMime(""));

        var encoded = Base64Encryptor.encodeMime("hello mime");
        assertEquals("hello mime", Base64Encryptor.decodeMime(encoded));

        assertNull(Base64Encryptor.decodeMime(null));
        assertNull(Base64Encryptor.decodeMime(""));
    }

    @Test
    void object() {
        assertNull(Base64Encryptor.encode((Object) null));
        assertNull(Base64Encryptor.decodeToObject(null));

        var list = new ArrayList<>(List.of("a", "b"));
        var encoded = Base64Encryptor.encode(list);
        assertEquals(list, Base64Encryptor.decodeToObject(encoded));
    }

    @Test
    void objectFilter() {
        var encoded = Base64Encryptor.encode(new File("test.txt"));
        assertThrows(BusinessException.class, () -> Base64Encryptor.decodeToObject(encoded));
    }
}
