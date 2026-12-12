package com.insight.utils.encrypt;

import com.insight.utils.Util;
import com.insight.utils.common.Base64Encryptor;
import com.insight.utils.pojo.base.BusinessException;

import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Arrays;

/**
 * @author 宣炳刚
 * @date 2025/8/26
 * @remark
 */
public class AesUtil {
    private static final int IV_LENGTH = 12;
    private static final SecureRandom RANDOM = new SecureRandom();

    /**
     * AES加密
     *
     * @param str 待加密字符串
     * @param key 密钥
     * @return 加密字符串
     */
    public static String aesEncrypt(String str, String key) {
        if (Util.isEmpty(str)) {
            return "";
        }

        try {
            byte[] keyBytes = key.getBytes(StandardCharsets.UTF_8);
            if (keyBytes.length != 16 && keyBytes.length != 24 && keyBytes.length != 32) {
                throw new BusinessException("AES 密钥长度必须为 16/24/32 字节");
            }

            byte[] iv = new byte[IV_LENGTH];
            RANDOM.nextBytes(iv);

            var cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.ENCRYPT_MODE, new SecretKeySpec(keyBytes, "AES"),
                    new GCMParameterSpec(128, iv));

            byte[] cipherText = cipher.doFinal(str.getBytes(StandardCharsets.UTF_8));
            byte[] output = ByteBuffer.allocate(iv.length + cipherText.length)
                    .put(iv).put(cipherText).array();

            return Base64Encryptor.encode(output);
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            throw new BusinessException(e.getMessage());
        }
    }

    /**
     * AES解密
     *
     * @param str 待解密字符串
     * @param key 密钥
     * @return 解密字符串
     */
    public static String aesDecrypt(String str, String key) {
        if (Util.isEmpty(str)) {
            return "";
        }

        try {
            byte[] keyBytes = key.getBytes(StandardCharsets.UTF_8);
            byte[] all = Base64Encryptor.decode(str);
            if (all == null || all.length < IV_LENGTH) {
                throw new BusinessException("AES 密文长度不合法");
            }

            byte[] iv = Arrays.copyOfRange(all, 0, IV_LENGTH);
            byte[] cipherText = Arrays.copyOfRange(all, IV_LENGTH, all.length);

            var cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.DECRYPT_MODE, new SecretKeySpec(keyBytes, "AES"),
                    new GCMParameterSpec(128, iv));

            return new String(cipher.doFinal(cipherText), StandardCharsets.UTF_8);
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            throw new BusinessException(e.getMessage());
        }
    }
}
