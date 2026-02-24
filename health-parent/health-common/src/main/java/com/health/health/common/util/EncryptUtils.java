package com.health.health.common.util;

import lombok.extern.slf4j.Slf4j;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * 加密工具类
 */
@Slf4j
public class EncryptUtils {

    private static final String AES = "AES";
    private static final String AES_ALGORITHM = "AES/ECB/PKCS5Padding";
    private static final int AES_KEY_SIZE = 128;
    private static final int SALT_LENGTH = 16;

    /**
     * MD5加密
     */
    public static String md5(String input) {
        if (input == null) {
            return null;
        }
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] bytes = md.digest(input.getBytes(StandardCharsets.UTF_8));
            return bytesToHex(bytes);
        } catch (Exception e) {
            log.error("MD5 encryption failed", e);
            return null;
        }
    }

    /**
     * SHA-256加密
     */
    public static String sha256(String input) {
        if (input == null) {
            return null;
        }
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] bytes = md.digest(input.getBytes(StandardCharsets.UTF_8));
            return bytesToHex(bytes);
        } catch (Exception e) {
            log.error("SHA-256 encryption failed", e);
            return null;
        }
    }

    /**
     * Base64编码
     */
    public static String base64Encode(String input) {
        if (input == null) {
            return null;
        }
        return Base64.getEncoder().encodeToString(input.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * Base64解码
     */
    public static String base64Decode(String input) {
        if (input == null) {
            return null;
        }
        try {
            byte[] bytes = Base64.getDecoder().decode(input);
            return new String(bytes, StandardCharsets.UTF_8);
        } catch (Exception e) {
            log.error("Base64 decode failed", e);
            return null;
        }
    }

    /**
     * AES加密
     */
    public static String aesEncrypt(String input, String key) {
        if (input == null || key == null) {
            return null;
        }
        try {
            byte[] keyBytes = ensureKeyLength(key, 16);
            SecretKeySpec secretKey = new SecretKeySpec(keyBytes, AES);
            Cipher cipher = Cipher.getInstance(AES_ALGORITHM);
            cipher.init(Cipher.ENCRYPT_MODE, secretKey);
            byte[] encrypted = cipher.doFinal(input.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(encrypted);
        } catch (Exception e) {
            log.error("AES encryption failed", e);
            return null;
        }
    }

    /**
     * AES解密
     */
    public static String aesDecrypt(String encrypted, String key) {
        if (encrypted == null || key == null) {
            return null;
        }
        try {
            byte[] keyBytes = ensureKeyLength(key, 16);
            SecretKeySpec secretKey = new SecretKeySpec(keyBytes, AES);
            Cipher cipher = Cipher.getInstance(AES_ALGORITHM);
            cipher.init(Cipher.DECRYPT_MODE, secretKey);
            byte[] decoded = Base64.getDecoder().decode(encrypted);
            byte[] decrypted = cipher.doFinal(decoded);
            return new String(decrypted, StandardCharsets.UTF_8);
        } catch (Exception e) {
            log.error("AES decryption failed", e);
            return null;
        }
    }

    /**
     * 生成随机盐值
     */
    public static String generateSalt() {
        SecureRandom random = new SecureRandom();
        byte[] salt = new byte[SALT_LENGTH];
        random.nextBytes(salt);
        return bytesToHex(salt);
    }

    /**
     * 生成随机密码
     */
    public static String generatePassword(int length) {
        if (length < 8) {
            length = 8;
        }
        String lower = "abcdefghijklmnopqrstuvwxyz";
        String upper = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
        String digits = "0123456789";
        String special = "@#$%^&*";

        String allChars = lower + upper + digits + special;
        SecureRandom random = new SecureRandom();
        StringBuilder password = new StringBuilder();

        password.append(lower.charAt(random.nextInt(lower.length())));
        password.append(upper.charAt(random.nextInt(upper.length())));
        password.append(digits.charAt(random.nextInt(digits.length())));
        password.append(special.charAt(random.nextInt(special.length())));

        for (int i = 4; i < length; i++) {
            password.append(allChars.charAt(random.nextInt(allChars.length())));
        }

        return shuffleString(password.toString(), random);
    }

    /**
     * 比较两个哈希值是否相等（防止时序攻击）
     */
    public static boolean secureEquals(String a, String b) {
        if (a == null && b == null) {
            return true;
        }
        if (a == null || b == null) {
            return false;
        }
        byte[] aBytes = a.getBytes(StandardCharsets.UTF_8);
        byte[] bBytes = b.getBytes(StandardCharsets.UTF_8);
        if (aBytes.length != bBytes.length) {
            return false;
        }
        int result = 0;
        for (int i = 0; i < aBytes.length; i++) {
            result |= aBytes[i] ^ bBytes[i];
        }
        return result == 0;
    }

    /**
     * 字节数组转十六进制字符串
     */
    private static String bytesToHex(byte[] bytes) {
        StringBuilder result = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            result.append(String.format("%02x", b));
        }
        return result.toString();
    }

    /**
     * 确保密钥长度
     */
    private static byte[] ensureKeyLength(String key, int targetLength) {
        byte[] keyBytes = key.getBytes(StandardCharsets.UTF_8);
        if (keyBytes.length == targetLength) {
            return keyBytes;
        }
        byte[] result = new byte[targetLength];
        System.arraycopy(keyBytes, 0, result, 0, Math.min(keyBytes.length, targetLength));
        if (keyBytes.length < targetLength) {
            for (int i = keyBytes.length; i < targetLength; i++) {
                result[i] = 0;
            }
        }
        return result;
    }

    /**
     * 打乱字符串顺序
     */
    private static String shuffleString(String input, SecureRandom random) {
        char[] characters = input.toCharArray();
        for (int i = characters.length - 1; i > 0; i--) {
            int j = random.nextInt(i + 1);
            char temp = characters[i];
            characters[i] = characters[j];
            characters[j] = temp;
        }
        return new String(characters);
    }

    private EncryptUtils() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }
}
