package com.career.util;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Properties;

/**
 * 读取 app.properties 配置文件。
 * 配置文件放在 src/main/resources 下，打包后位于 WEB-INF/classes，用类加载器即可读取。
 */
public class AppConfig {

    private static final Properties PROPS = new Properties();

    static {
        try (InputStream in = AppConfig.class.getClassLoader().getResourceAsStream("app.properties")) {
            if (in == null) {
                throw new RuntimeException("找不到 app.properties 配置文件");
            }
            // 配置文件含中文注释，按 UTF-8 读取
            PROPS.load(new InputStreamReader(in, StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new RuntimeException("读取 app.properties 失败", e);
        }
    }

    public static String get(String key) {
        return PROPS.getProperty(key, "").trim();
    }

    public static int getInt(String key, int defaultValue) {
        try {
            return Integer.parseInt(get(key));
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }
}
