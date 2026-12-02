package com.career.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * 数据库工具类：负责获取连接和关闭资源。
 * 所有 DAO 都通过这里拿连接，数据库地址只需要在 app.properties 中改一处。
 */
public class DBUtil {

    static {
        try {
            // 加载 MySQL 驱动（新版驱动可自动注册，这里显式加载便于理解）
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("没有找到 MySQL 驱动", e);
        }
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(
                AppConfig.get("db.url"),
                AppConfig.get("db.user"),
                AppConfig.get("db.password"));
    }

    /** 按 ResultSet、Statement、Connection 的顺序关闭，参数可以为 null */
    public static void close(ResultSet rs, Statement st, Connection conn) {
        try {
            if (rs != null) rs.close();
        } catch (SQLException ignored) {
        }
        try {
            if (st != null) st.close();
        } catch (SQLException ignored) {
        }
        try {
            if (conn != null) conn.close();
        } catch (SQLException ignored) {
        }
    }
}
