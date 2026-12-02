package com.career.util;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * 技能词典：从岗位描述或用户填写的技能中提取标准技能词。
 * 岗位要求的技能和用户掌握的技能都用同一份词典提取，两边才能直接比较。
 *
 * 词表根据 4974 条岗位数据中各词的出现次数整理。
 * “沟通”“团队”这类几乎每个岗位都写的软技能，“网络”“安全”这类含义过宽的词，
 * 以及“招聘”“薪酬”这类常出现在公司简介（招聘简章、薪酬福利）中的词没有收录。
 */
public class SkillDict {

    private static final String[] SKILLS = {
            // 编程语言与开发
            "Java", "Python", "C++", "C#", "C语言", "JavaScript", "TypeScript", "PHP", "HTML", "CSS",
            "Vue", "React", "小程序", "Android", "iOS", "Spring Boot", "Spring", "MyBatis",
            // 数据库与运维
            "SQL", "MySQL", "Oracle", "Redis", "MongoDB", "Linux", "Git", "Docker", "运维",
            // 测试
            "软件测试", "自动化测试", "Selenium",
            // 数据与人工智能
            "算法", "数据分析", "数据挖掘", "统计", "机器学习", "深度学习", "PyTorch", "TensorFlow",
            "大模型", "NLP", "计算机视觉", "AI", "Hadoop", "Spark",
            // 工程与制造
            "嵌入式", "PLC", "电路设计", "CAD", "SolidWorks", "BIM", "建模", "质量管理", "检测", "实验",
            // 办公软件
            "Excel", "PPT", "Word", "Office",
            // 经济管理
            "会计", "审计", "税务", "ERP", "财务", "市场营销", "销售", "运营", "新媒体", "短视频", "直播",
            "剪辑", "文案", "项目管理", "供应链", "采购", "物流", "客户服务",
            // 语言与其他专业知识
            "英语", "日语", "法律", "化学", "医学", "护理"
    };

    /**
     * 采集的岗位描述大多是“岗位：… 公司：… 地区：… 学历：… 专业要求：… 薪资：… 采集关键词：…”这种拼接文本。
     * 专业要求已经单独计算专业分，采集关键词是爬虫的搜索词，都不是岗位对技能的要求，提取前先删掉这些字段。
     */
    private static final Pattern META_FIELDS = Pattern.compile(
            "(公司|地区|学历|专业要求|薪资|公司类型|公司规模|采集关键词)：.*?"
                    + "(?=\s(岗位|公司|地区|学历|专业要求|薪资|公司类型|公司规模|采集关键词)：|$)",
            Pattern.DOTALL);

    /** 每个技能词对应一个正则，按词典顺序保存 */
    private static final Map<String, Pattern> PATTERNS = new LinkedHashMap<>();

    static {
        for (String skill : SKILLS) {
            // 词中的空格可有可无，“Spring Boot” 也能匹配 “SpringBoot”
            String quoted = Pattern.quote(skill).replace(" ", "\\E\\s?\\Q");
            if (skill.matches("[A-Za-z].*")) {
                // 英文技能词要求前后不是英文字母，避免 Java 匹配到 JavaScript、AI 匹配到 email
                PATTERNS.put(skill, Pattern.compile("(?<![A-Za-z])" + quoted + "(?![A-Za-z])",
                        Pattern.CASE_INSENSITIVE));
            } else {
                PATTERNS.put(skill, Pattern.compile(quoted));
            }
        }
    }

    /** 从一段文字中提取出现过的技能词，结果按词典顺序排列 */
    public static Set<String> extract(String text) {
        Set<String> result = new LinkedHashSet<>();
        if (text == null || text.isBlank()) {
            return result;
        }
        for (Map.Entry<String, Pattern> e : PATTERNS.entrySet()) {
            if (e.getValue().matcher(text).find()) {
                result.add(e.getKey());
            }
        }
        // Spring Boot 已经包含 Spring，去掉重复的 Spring
        if (result.contains("Spring Boot")) {
            result.remove("Spring");
        }
        return result;
    }

    /**
     * 提取用户掌握的技能，并补上被包含的技能：
     * 会 MySQL 或 Oracle 就会 SQL，会 Spring Boot 就会 Spring。
     * 否则岗位要求 SQL 时，填了 MySQL 的学生会被误判为缺少 SQL。
     */
    public static Set<String> extractUserSkills(String text) {
        Set<String> result = extract(text);
        if (result.contains("MySQL") || result.contains("Oracle")) {
            result.add("SQL");
        }
        if (result.contains("Spring Boot")) {
            result.add("Spring");
        }
        return result;
    }

    /** 提取岗位要求的技能（去掉描述中的元数据字段后），最多保留 8 个，用逗号连接后存入 job.required_skills */
    public static String extractForJob(String jobName, String description) {
        String content = description == null ? "" : META_FIELDS.matcher(description).replaceAll(" ");
        List<String> list = new ArrayList<>(extract(jobName + " " + content));
        if (list.size() > 8) {
            list = list.subList(0, 8);
        }
        return String.join(",", list);
    }

    /** 把数据库中逗号分隔的技能串拆成集合。不能按空格拆，否则 “Spring Boot” 会被拆成两个词 */
    public static Set<String> split(String joined) {
        Set<String> set = new LinkedHashSet<>();
        if (joined == null) {
            return set;
        }
        for (String s : joined.split("[,，、]+")) {
            if (!s.isBlank()) {
                set.add(s.trim());
            }
        }
        return set;
    }
}
