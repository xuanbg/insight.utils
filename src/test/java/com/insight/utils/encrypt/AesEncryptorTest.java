package com.insight.utils.encrypt;

import com.insight.utils.pojo.base.BusinessException;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

import static org.junit.jupiter.api.Assertions.*;

/**
 * {@link AesEncryptor} 单元测试
 */
class AesEncryptorTest {

    private static final String KEY_16 = Base64.getEncoder()
            .encodeToString("0123456789abcdef".getBytes(StandardCharsets.UTF_8));
    private static final String KEY_24 = Base64.getEncoder()
            .encodeToString("0123456789abcdef01234567".getBytes(StandardCharsets.UTF_8));
    private static final String KEY_32 = Base64.getEncoder()
            .encodeToString("0123456789abcdef0123456789abcdef".getBytes(StandardCharsets.UTF_8));

    @Test
    void encryptAndDecrypt() {
        for (var key : new String[]{KEY_16, KEY_24, KEY_32}) {
            var encryptor = new AesEncryptor(key);
            var encrypted = encryptor.encrypt("hello 中文");
            assertNotEquals("hello 中文", encrypted);
            assertEquals("hello 中文", encryptor.decrypt(encrypted));
        }
    }

    @Test
    void nullAndBlank() {
        var encryptor = new AesEncryptor(KEY_16);
        assertNull(encryptor.encrypt(null));
        assertNull(encryptor.decrypt(null));
        assertNull(encryptor.decrypt(""));
        assertNull(encryptor.decrypt("   "));
    }

    @Test
    void invalidKey() {
        assertThrows(BusinessException.class, () -> new AesEncryptor(null));
        assertThrows(BusinessException.class, () -> new AesEncryptor(""));
        assertThrows(BusinessException.class, () -> new AesEncryptor("!!!"));
        assertThrows(BusinessException.class, () -> new AesEncryptor(Base64.getEncoder()
                .encodeToString("short".getBytes(StandardCharsets.UTF_8))));
    }

    @Test
    void invalidCipherText() {
        var encryptor = new AesEncryptor(KEY_16);
        var tooShort = Base64.getEncoder().encodeToString(new byte[5]);
        assertThrows(BusinessException.class, () -> encryptor.decrypt(tooShort));

        var encrypted = encryptor.encrypt("data");
        var bytes = Base64.getDecoder().decode(encrypted);
        bytes[bytes.length - 1] ^= 0x7f;
        var tampered = Base64.getEncoder().encodeToString(bytes);
        assertThrows(BusinessException.class, () -> encryptor.decrypt(tampered));
    }

    @Test
    void defaultConstructor() {
        var env = System.getenv("AES_KEY");
        if (env == null || env.isBlank()) {
            assertThrows(BusinessException.class, AesEncryptor::new);
        } else {
            assertNotNull(new AesEncryptor());
        }
    }
}
