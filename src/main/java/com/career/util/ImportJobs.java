package com.career.util;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.BufferedReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * 一次性导入程序：把 data/ncss_jobs_clean.jsonl 中的岗位导入 job 表。
 * 文件每行是一个 JSON 对象，对应一个岗位。
 * 运行方式：在 IDEA 中直接运行 main 方法，或在命令行传入文件路径。
 */
public class ImportJobs {

    private static final String SQL = "INSERT IGNORE INTO job(job_code, job_name, company_name, area_name, "
            + "salary_low, salary_high, degree_name, major, required_skills, category, company_type, company_size, "
            + "description, source_url) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?)";

    public static void main(String[] args) throws Exception {
        Path file = Path.of(args.length > 0 ? args[0] : "data/ncss_jobs_clean.jsonl");
        int lineCount = 0;
        int before;
        int after;

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL);
             BufferedReader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {

            before = countJobs(conn);
            // 关闭自动提交，攒够一批再提交，速度比逐条插入快很多
            conn.setAutoCommit(false);
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) {
                    continue;
                }
                JsonObject o = JsonParser.parseString(line).getAsJsonObject();
                ps.setString(1, text(o, "job_id"));
                ps.setString(2, cut(text(o, "job_name"), 100));
                ps.setString(3, cut(text(o, "company_name"), 100));
                ps.setString(4, text(o, "area_name"));
                ps.setDouble(5, number(o, "salary_low"));
                ps.setDouble(6, number(o, "salary_high"));
                ps.setString(7, text(o, "degree_name"));
                ps.setString(8, cut(text(o, "major"), 255));
                // 导入时顺便用技能词典提取岗位要求的技能，匹配时直接使用
                ps.setString(9, SkillDict.extractForJob(text(o, "job_name"), text(o, "description")));
                ps.setString(10, text(o, "keyword"));
                ps.setString(11, text(o, "company_type"));
                ps.setString(12, cleanSize(text(o, "company_size")));
                ps.setString(13, text(o, "description"));
                ps.setString(14, cut(text(o, "source_url"), 200));
                ps.addBatch();
                lineCount++;

                if (lineCount % 500 == 0) {
                    ps.executeBatch();
                    conn.commit();
                }
            }
            ps.executeBatch();
            conn.commit();
            after = countJobs(conn);
        }
        // 开启 rewriteBatchedStatements 后，executeBatch 不返回每条的影响行数，所以用导入前后的总数相减
        System.out.println("读取 " + lineCount + " 行，新增 " + (after - before) + " 个岗位（重复编号的岗位会被忽略）");
    }

    private static String text(JsonObject o, String key) {
        JsonElement e = o.get(key);
        return (e == null || e.isJsonNull()) ? "" : e.getAsString().trim();
    }

    private static double number(JsonObject o, String key) {
        JsonElement e = o.get(key);
        return (e == null || e.isJsonNull()) ? 0 : e.getAsDouble();
    }

    private static String cut(String s, int max) {
        return s.length() > max ? s.substring(0, max) : s;
    }

    /** 原始数据中有 “None”“员工数量” 这类无效的公司规模，统一置空 */
    private static String cleanSize(String size) {
        return size.endsWith("人") || size.endsWith("以上") ? size : "";
    }

    private static int countJobs(Connection conn) throws SQLException {
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM job")) {
            rs.next();
            return rs.getInt(1);
        }
    }
}
