package com.career.util;

import java.util.regex.Pattern;

/** 页面显示用的文字处理 */
public class TextUtil {

    private static final String LABELS = "岗位|用人单位|公司|地区|学历|专业要求|薪资|公司类型|公司规模|采集关键词";

    /**
     * 采集的岗位描述大多是“岗位：… 公司：… 地区：… 学历：… 专业要求：… 薪资：… 采集关键词：…”。
     * 这些字段在页面其他位置已经单独显示过，这里把它们删掉，只留下真正的岗位内容。
     */
    private static final Pattern META = Pattern.compile(
            "(" + LABELS + ")：.*?(?=\\s(" + LABELS + ")：|$)", Pattern.DOTALL);

    /** 返回去掉元数据字段后的描述；没有实际内容时返回空串 */
    public static String cleanDescription(String description) {
        if (description == null) {
            return "";
        }
        return META.matcher(description).replaceAll(" ").replaceAll("\\s{2,}", " ").trim();
    }

    /** 公司名称的第一个字，用作列表中的头像文字 */
    public static String firstChar(String text) {
        if (text == null || text.isBlank()) {
            return "?";
        }
        return text.trim().substring(0, 1);
    }
}
