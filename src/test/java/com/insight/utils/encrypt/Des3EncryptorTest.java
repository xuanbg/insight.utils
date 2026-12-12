package com.insight.utils.encrypt;

import com.insight.utils.pojo.base.BusinessException;
import org.apache.commons.codec.binary.Base64;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;

/**
 * {@link Des3Encryptor} 单元测试
 */
class Des3EncryptorTest {

    private static final String KEY = "123456789012345678901234";

    @Test
    void constructor() {
        assertNotNull(new Des3Encryptor(KEY));
        assertNotNull(new Des3Encryptor(KEY.getBytes(StandardCharsets.UTF_8)));
        assertThrows(BusinessException.class, () -> new Des3Encryptor((byte[]) null));
        assertThrows(BusinessException.class, () -> new Des3Encryptor(new byte[23]));
    }

    @Test
    void encryptAndDecryptBytes() {
        var encryptor = new Des3Encryptor(KEY);
        var encrypted = encryptor.encrypt("hello 中文");

        assertNotNull(encrypted);
        assertEquals("hello 中文", encryptor.decrypt(encrypted));
    }

    @Test
    void encryptAndDecryptString() {
        var encryptor = new Des3Encryptor(KEY);
        var encrypted = encryptor.encrypt("hello 中文");
        var base64 = Base64.encodeBase64String(encrypted);

        assertEquals("hello 中文", encryptor.decrypt(base64));
    }

    @Test
    void transformation() {
        var encryptor = new Des3Encryptor(KEY);
        var bytes = "hello".getBytes(StandardCharsets.UTF_8);
        var encrypted = encryptor.encrypt("DESede/ECB/PKCS5Padding", bytes);

        assertEquals("hello", encryptor.decrypt("DESede/ECB/PKCS5Padding", encrypted));
        assertThrows(BusinessException.class, () -> encryptor.encrypt("bad-transformation", bytes));
        assertThrows(BusinessException.class, () -> encryptor.decrypt("bad-transformation", encrypted));
    }
}
