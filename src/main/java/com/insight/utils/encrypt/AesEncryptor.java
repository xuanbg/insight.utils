package com.insight.utils.encrypt;

import com.insight.utils.pojo.base.BusinessException;

import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Base64;

public final class AesEncryptor {

    private static final String CIPHER = "AES/GCM/NoPadding";
    private static final int IV_LENGTH = 12;
    private static final int TAG_BITS = 128;
    private static final SecureRandom RANDOM = new SecureRandom();

    private final SecretKeySpec secretKeySpec;

    /**
     * 不再提供硬编码默认密钥。
     * 保留无参构造仅为兼容旧调用，实际密钥从环境变量 AES_KEY 读取。
     */
    public AesEncryptor() {
        this(requireEnvKey());
    }

    public AesEncryptor(String key) {
        this.secretKeySpec = getSecretKey(key);
    }

    private static String requireEnvKey() {
        String key = System.getenv("AES_KEY");
        if (key == null || key.isBlank()) {
            throw new BusinessException("未配置 AES_KEY（Base64 编码的 16/24/32 字节密钥）");
        }
        return key;
    }

    public String encrypt(String content) {
        if (content == null) {
            return null;
        }

        try {
            byte[] iv = new byte[IV_LENGTH];
            RANDOM.nextBytes(iv);

            Cipher cipher = Cipher.getInstance(CIPHER);
            cipher.init(Cipher.ENCRYPT_MODE, secretKeySpec, new GCMParameterSpec(TAG_BITS, iv));

            byte[] cipherText = cipher.doFinal(content.getBytes(StandardCharsets.UTF_8));
            byte[] output = ByteBuffer.allocate(iv.length + cipherText.length)
                    .put(iv).put(cipherText).array();

            return Base64.getEncoder().encodeToString(output);
        } catch (Exception e) {
            throw new BusinessException("AES 加密失败: " + e.getMessage());
        }
    }

    public String decrypt(String content) {
        if (content == null || content.isBlank()) {
            return null;
        }

        try {
            byte[] all = Base64.getDecoder().decode(content);
            if (all.length < IV_LENGTH + TAG_BITS / 8) {
                throw new BusinessException("AES 密文长度不合法");
            }

            byte[] iv = Arrays.copyOfRange(all, 0, IV_LENGTH);
            byte[] cipherText = Arrays.copyOfRange(all, IV_LENGTH, all.length);

            Cipher cipher = Cipher.getInstance(CIPHER);
            cipher.init(Cipher.DECRYPT_MODE, secretKeySpec, new GCMParameterSpec(TAG_BITS, iv));

            return new String(cipher.doFinal(cipherText), StandardCharsets.UTF_8);
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            throw new BusinessException("AES 解密失败: " + e.getMessage());
        }
    }

    private static SecretKeySpec getSecretKey(String key) {
        if (key == null || key.isBlank()) {
            throw new BusinessException("AES 密钥不能为空");
        }

        byte[] keyBytes;
        try {
            keyBytes = Base64.getDecoder().decode(key);
        } catch (IllegalArgumentException e) {
            throw new BusinessException("AES 密钥必须是合法的 Base64 字符串");
        }

        if (keyBytes.length != 16 && keyBytes.length != 24 && keyBytes.length != 32) {
            throw new BusinessException("AES 密钥长度必须为 128/192/256 位");
        }

        return new SecretKeySpec(keyBytes, "AES");
    }
}