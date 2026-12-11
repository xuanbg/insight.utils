package com.insight.utils.encrypt;


import com.insight.utils.common.Base64Encryptor;
import com.insight.utils.pojo.base.BusinessException;

import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Base64;

/**
 * @author duxl
 * @date 2017-08-23
 * @remark AES加解密类
 */
public final class AesEncryptor {

    /**
     * 指定AES算法
     */
    private static final String KEY_ALGORITHM = "AES";
    /**
     * 默认密码算法
     */
    private static final String DEFAULT_CIPHER_ALGORITHM = "AES/GCM/NoPadding";

    /**
     * 密钥key
     */
    private static final String defaultKey = "apinaes";
    /**
     * 加密秘钥
     */
    SecretKeySpec secretKeySpec = null;

    /**
     * 默认构造函数
     */
    public AesEncryptor() {
        this(defaultKey);
    }

    /**
     * 使用指定的密钥键
     *
     * @param key 密钥键
     */
    public AesEncryptor(String key) {
        secretKeySpec = getSecretKey(key);
    }

    /**
     * AES 加密操作
     *
     * @param content 待加密内容
     * @return 返回Base64转码后的加密数据
     */
    public String encrypt(String content) {
        try {
            var iv = new byte[12];
            SecureRandom.getInstanceStrong().nextBytes(iv);

            var cipher = Cipher.getInstance(DEFAULT_CIPHER_ALGORITHM);
            cipher.init(Cipher.ENCRYPT_MODE, secretKeySpec, new GCMParameterSpec(128, iv));

            var bytes = cipher.doFinal(Base64Encryptor.decode(content));
            var result = ByteBuffer.allocate(12 + bytes.length).put(iv).put(bytes).array();
            return Base64Encryptor.encode(result);
        } catch (Exception e) {
            throw new BusinessException(e.getMessage());
        }
    }

    /**
     * AES 解密操作
     *
     * @param content 密文
     * @return 明文
     */
    public String decrypt(String content) {
        try {
            var bytes = Base64Encryptor.decode(content);
            var iv = Arrays.copyOfRange(bytes, 0, 12);
            var result = Arrays.copyOfRange(bytes, 12, bytes.length);

            var cipher = Cipher.getInstance(DEFAULT_CIPHER_ALGORITHM);
            cipher.init(Cipher.DECRYPT_MODE, secretKeySpec, new GCMParameterSpec(128, iv));

            return new String(cipher.doFinal(result), StandardCharsets.UTF_8);
        } catch (Exception e) {
            throw new BusinessException(e.getMessage());
        }
    }

    /**
     * 生成加密秘钥
     *
     * @return SecretKeySpec
     */
    private SecretKeySpec getSecretKey(final String key) {
        // key 必须是 Base64/Hex 编码的 16/24/32 字节密钥，或由配置中心下发
        byte[] keyBytes = Base64.getDecoder().decode(key);
        if (keyBytes.length != 16 && keyBytes.length != 24 && keyBytes.length != 32) {
            throw new BusinessException("AES 密钥长度必须为 128/192/256 位");
        }

        return new SecretKeySpec(keyBytes, "AES");
    }
}
