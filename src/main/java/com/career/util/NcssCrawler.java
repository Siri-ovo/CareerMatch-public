package com.career.util;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 国家大学生就业服务平台（NCSS）岗位采集程序，独立运行，不属于网站本身。
 *
 * 两种模式：
 *   details  [最多处理几条]      给数据库中只有列表摘要的岗位补抓详情页里的真实岗位描述
 *   keywords 关键词1,关键词2 [每个关键词最多几页]   按关键词搜索新岗位，连同详情一起存入数据库
 *
 * 礼貌采集：每次请求之间间隔 1 秒；遇到 403、429（被限制访问）立即停止。
 * 两种模式都可以中断后重新运行：details 只处理还没有真实描述的岗位，keywords 跳过已存在的岗位编号。
 */
public class NcssCrawler {

    private static final String BASE = "https://www.ncss.cn";
    private static final long INTERVAL_MILLIS = 1000;
    private static final int MAX_CONSECUTIVE_FAILS = 5;

    /** 详情页把数据写在 var data = {...}; 这段脚本里 */
    private static final Pattern DATA_PATTERN = Pattern.compile("var\\s+data\\s*=\\s*(\\{.*?\\});", Pattern.DOTALL);

    private final HttpClient client = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .followRedirects(HttpClient.Redirect.NORMAL)
            .build();
    private int consecutiveFails = 0;

    public static void main(String[] args) throws Exception {
        if (args.length == 0) {
            System.out.println("用法：details [最多条数] 或 keywords 关键词1,关键词2 [每个关键词最多页数]");
            return;
        }
        NcssCrawler crawler = new NcssCrawler();
        if ("details".equals(args[0])) {
            int limit = args.length > 1 ? Integer.parseInt(args[1]) : Integer.MAX_VALUE;
            crawler.fillDetails(limit);
        } else if ("keywords".equals(args[0])) {
            List<String> keywords = Arrays.asList(args[1].split("[,，]"));
            int pages = args.length > 2 ? Integer.parseInt(args[2]) : 10;
            crawler.crawlKeywords(keywords, pages);
        }
    }

    // ---------------- 模式一：给现有岗位补详情 ----------------

    void fillDetails(int limit) throws Exception {
        // 采集时拼出来的摘要以“岗位：”开头、包含“采集关键词：”，说明还没有真实描述。
        // 只看开头不够：个别真实描述也以“岗位：”开头
        String select = "SELECT id, job_code, job_name FROM job WHERE job_code IS NOT NULL "
                + "AND description LIKE '岗位：%采集关键词：%' ORDER BY id LIMIT ?";
        List<Object[]> todo = new ArrayList<>();
        try (Connection conn = DBUtil.getConnection(); PreparedStatement ps = conn.prepareStatement(select)) {
            ps.setInt(1, Math.min(limit, 100000));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    todo.add(new Object[]{rs.getInt(1), rs.getString(2), rs.getString(3)});
                }
            }
        }
        System.out.println("待补详情的岗位：" + todo.size() + " 个");

        int filled = 0;
        int empty = 0;
        String update = "UPDATE job SET description = ?, required_skills = ? WHERE id = ?";
        try (Connection conn = DBUtil.getConnection(); PreparedStatement ps = conn.prepareStatement(update)) {
            for (int i = 0; i < todo.size(); i++) {
                int id = (int) todo.get(i)[0];
                String code = (String) todo.get(i)[1];
                String name = (String) todo.get(i)[2];

                JsonObject data = fetchDetail(code);
                if (data == null) {
                    if (consecutiveFails >= MAX_CONSECUTIVE_FAILS) {
                        System.out.println("连续失败 " + consecutiveFails + " 次，停止。已补 " + filled + " 个");
                        return;
                    }
                    continue;
                }
                String desc = cleanDescription(text(data.getAsJsonObject("job"), "description"));
                if (desc.isEmpty()) {
                    // 平台上这个岗位本来就没写描述，改成不以“岗位：”开头，下次不再重复抓取
                    empty++;
                    desc = "（招聘单位未填写岗位描述）";
                } else {
                    filled++;
                }
                ps.setString(1, desc);
                ps.setString(2, SkillDict.extractForJob(name, desc));
                ps.setInt(3, id);
                ps.executeUpdate();

                if ((i + 1) % 50 == 0) {
                    System.out.println("进度 " + (i + 1) + "/" + todo.size() + "，补到描述 " + filled + " 个，无描述 " + empty + " 个");
                }
            }
        }
        System.out.println("完成：补到描述 " + filled + " 个，平台上本来就没有描述的 " + empty + " 个");
    }

    // ---------------- 模式二：按关键词采集新岗位 ----------------

    void crawlKeywords(List<String> keywords, int maxPages) throws Exception {
        String insert = "INSERT IGNORE INTO job(job_code, job_name, company_name, area_name, salary_low, salary_high, "
                + "degree_name, major, required_skills, category, company_type, company_size, description, source_url) "
                + "VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
        int added = 0;
        try (Connection conn = DBUtil.getConnection(); PreparedStatement ps = conn.prepareStatement(insert)) {
            for (String keyword : keywords) {
                keyword = keyword.trim();
                int keywordAdded = 0;
                for (int page = 1; page <= maxPages; page++) {
                    JsonArray list = fetchList(keyword, page);
                    if (list == null) {
                        if (consecutiveFails >= MAX_CONSECUTIVE_FAILS) {
                            System.out.println("连续失败，停止。本次共新增 " + added + " 个");
                            return;
                        }
                        break;
                    }
                    if (list.isEmpty()) {
                        break;
                    }
                    for (JsonElement e : list) {
                        JsonObject item = e.getAsJsonObject();
                        String code = text(item, "jobId");
                        if (code.isEmpty() || exists(conn, code)) {
                            continue;
                        }
                        String name = text(item, "jobName");
                        JsonObject detail = fetchDetail(code);
                        String desc = detail == null ? "" : cleanDescription(text(detail.getAsJsonObject("job"), "description"));
                        if (desc.isEmpty()) {
                            desc = "（招聘单位未填写岗位描述）";
                        }
                        ps.setString(1, code);
                        ps.setString(2, cut(name, 100));
                        ps.setString(3, cut(text(item, "corpName"), 100));
                        ps.setString(4, cut(text(item, "areaName"), 20));
                        ps.setDouble(5, number(item, "lowMonthPay"));
                        ps.setDouble(6, number(item, "highMonthPay"));
                        ps.setString(7, cut(text(item, "degreeName"), 20));
                        ps.setString(8, cut(text(item, "major"), 255));
                        ps.setString(9, SkillDict.extractForJob(name, desc));
                        ps.setString(10, cut(keyword, 30));
                        ps.setString(11, cut(text(item, "property"), 30));
                        String size = text(item, "corpScale");
                        ps.setString(12, size.endsWith("人") || size.endsWith("以上") ? cut(size, 20) : "");
                        ps.setString(13, desc);
                        ps.setString(14, BASE + "/student/m/jobs/" + code + "/detail.html");
                        added += ps.executeUpdate();
                        keywordAdded++;
                    }
                }
                System.out.println("关键词 " + keyword + "：新增 " + keywordAdded + " 个，累计 " + added + " 个");
            }
        }
        System.out.println("完成：本次共新增 " + added + " 个岗位");
    }

    private boolean exists(Connection conn, String code) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("SELECT 1 FROM job WHERE job_code = ?")) {
            ps.setString(1, code);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    // ---------------- 网络请求 ----------------

    private JsonArray fetchList(String keyword, int page) {
        String url = BASE + "/student/m/api/jobs/jobslist?offset=" + page + "&limit=20&sourcesName=0&jobName="
                + URLEncoder.encode(keyword, StandardCharsets.UTF_8);
        String body = get(url);
        if (body == null) {
            return null;
        }
        try {
            JsonElement data = JsonParser.parseString(body).getAsJsonObject().get("data");
            if (data == null || !data.isJsonObject() || !data.getAsJsonObject().has("list")) {
                return new JsonArray();
            }
            return data.getAsJsonObject().getAsJsonArray("list");
        } catch (RuntimeException e) {
            return new JsonArray();
        }
    }

    private JsonObject fetchDetail(String code) {
        String html = get(BASE + "/student/m/jobs/" + code + "/detail.html");
        if (html == null) {
            return null;
        }
        Matcher m = DATA_PATTERN.matcher(html);
        if (!m.find()) {
            return null;
        }
        try {
            JsonObject data = JsonParser.parseString(m.group(1)).getAsJsonObject();
            return data.has("job") ? data : null;
        } catch (RuntimeException e) {
            return null;
        }
    }

    /** 发 GET 请求，成功返回内容，失败返回 null。每次请求前先等 1 秒，控制访问频率 */
    private String get(String url) {
        try {
            Thread.sleep(INTERVAL_MILLIS);
            HttpRequest request = HttpRequest.newBuilder(URI.create(url))
                    .timeout(Duration.ofSeconds(20))
                    .header("User-Agent", "Mozilla/5.0 career-match-course-project")
                    .header("Referer", BASE + "/student/m/jobs/index.html")
                    .GET().build();
            HttpResponse<String> resp = client.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            int code = resp.statusCode();
            if (code == 403 || code == 429) {
                System.out.println("网站返回 " + code + "，说明访问太频繁或被限制，立即停止");
                consecutiveFails = MAX_CONSECUTIVE_FAILS;
                return null;
            }
            if (code != 200) {
                consecutiveFails++;
                System.out.println("请求失败 " + code + "：" + url);
                return null;
            }
            consecutiveFails = 0;
            return resp.body();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            consecutiveFails = MAX_CONSECUTIVE_FAILS;
            return null;
        } catch (Exception e) {
            consecutiveFails++;
            System.out.println("请求出错 " + e.getClass().getSimpleName() + "：" + url);
            return null;
        }
    }

    // ---------------- 文本处理 ----------------

    /** 描述可能带 HTML 标签和实体，转成纯文本；连续空行压成一行 */
    static String cleanDescription(String raw) {
        if (raw == null) {
            return "";
        }
        String s = raw.replaceAll("(?i)<br\\s*/?>|</p>|</div>|</li>", "\n")
                .replaceAll("<[^>]+>", "")
                .replace("&nbsp;", " ").replace("&lt;", "<").replace("&gt;", ">")
                .replace("&quot;", "\"").replace("&amp;", "&")
                .replaceAll("[ \\t\\u3000]+\\n", "\n")
                .replaceAll("\\n{3,}", "\n\n")
                .trim();
        return s.length() > 20000 ? s.substring(0, 20000) : s;
    }

    private static String text(JsonObject o, String key) {
        if (o == null) {
            return "";
        }
        JsonElement e = o.get(key);
        return (e == null || e.isJsonNull()) ? "" : e.getAsString().trim();
    }

    private static double number(JsonObject o, String key) {
        JsonElement e = o.get(key);
        try {
            double v = (e == null || e.isJsonNull()) ? 0 : e.getAsDouble();
            return Double.isFinite(v) && v >= 0 && v <= 500 ? v : 0;
        } catch (RuntimeException ex) {
            return 0;
        }
    }

    private static String cut(String s, int max) {
        return s.length() > max ? s.substring(0, max) : s;
    }
}
