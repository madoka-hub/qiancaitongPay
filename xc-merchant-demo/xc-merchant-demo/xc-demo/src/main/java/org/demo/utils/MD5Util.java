package org.demo.utils;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * MD5签名
 */
public class MD5Util {

    public static String sign(String text) throws Exception {
        return sign(text, StandardCharsets.UTF_8.displayName());
    }

    public static String sign(String text, String charset) throws Exception {
        return sign(text.getBytes(charset));
    }

    public static String sign(byte[] bytes) throws NoSuchAlgorithmException {
        MessageDigest md = MessageDigest.getInstance("MD5");
        return byte2hex(md.digest(bytes));
    }

    private static String byte2hex(byte[] paramArrayOfByte) {
        StringBuilder localStringBuffer = new StringBuilder();
        for (byte b : paramArrayOfByte) {
            localStringBuffer.append(Integer
                    .toHexString(256 + (b & 0xFF))
                    .substring(1).toUpperCase());
        }
        return localStringBuffer.toString();
    }
}
