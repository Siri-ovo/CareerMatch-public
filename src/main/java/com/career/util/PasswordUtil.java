package com.career.util;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;

/**
 * 密码工具类。数据库中不保存明文，只保存“加盐、多轮计算”后的结果。
 *
 * 采用 PBKDF2（JDK 自带的 PBKDF2WithHmacSHA256），把“盐 + 密码”反复计算 12 万次。
 * 单次 SHA-256 在显卡上每秒能算几十亿次，数据库泄露后弱密码很快会被试出来；
 * 计算 12 万次后，每猜一个密码的代价放大了 12 万倍，而正常登录只多花几十毫秒。
 * 加盐保证两个用户即使密码相同，保存的结果也不同。
 *
 * 保存格式：pbkdf2$迭代次数$结果的十六进制，例如 pbkdf2$120000$3f9a...
 * 早期版本保存的是单次 SHA-256（64 位十六进制），仍可验证，用户登录成功后会自动升级。
 */
public class PasswordUtil {

    private static final int ITERATIONS = 120_000;
    private static final int KEY_BITS = 256;
    private static final String PREFIX = "pbkdf2$";

    /** 生成 16 字节随机盐，转成 32 位十六进制字符串 */
    public static String newSalt() {
        byte[] bytes = new byte[16];
        new SecureRandom().nextBytes(bytes);
        return toHex(bytes);
    }

    public static String hash(String salt, String plainPassword) {
        return PREFIX + ITERATIONS + "$" + toHex(pbkdf2(salt, plainPassword, ITERATIONS));
    }

    public static boolean matches(String salt, String plainPassword, String saved) {
        if (saved == null || plainPassword == null) {
            return false;
        }
        String computed;
        if (saved.startsWith(PREFIX)) {
            String[] parts = saved.split("\\$");
            int iterations = Integer.parseInt(parts[1]);
            computed = PREFIX + iterations + "$" + toHex(pbkdf2(salt, plainPassword, iterations));
        } else {
            computed = legacySha256(salt, plainPassword);
        }
        // MessageDigest.isEqual 的比较时间与内容无关，避免通过比较耗时推测结果
        return MessageDigest.isEqual(computed.getBytes(StandardCharsets.UTF_8),
                saved.getBytes(StandardCharsets.UTF_8));
    }

    /** 是否还是旧的单次 SHA-256 格式，需要升级 */
    public static boolean needsUpgrade(String saved) {
        return saved == null || !saved.startsWith(PREFIX);
    }

    private static byte[] pbkdf2(String salt, String plainPassword, int iterations) {
        try {
            PBEKeySpec spec = new PBEKeySpec(plainPassword.toCharArray(),
                    salt.getBytes(StandardCharsets.UTF_8), iterations, KEY_BITS);
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new RuntimeException(e);
        }
    }

    private static String legacySha256(String salt, String plainPassword) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            return toHex(md.digest((salt + plainPassword).getBytes(StandardCharsets.UTF_8)));
        } catch (GeneralSecurityException e) {
            throw new RuntimeException(e);
        }
    }

    private static String toHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }
}
