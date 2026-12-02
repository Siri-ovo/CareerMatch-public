package com.career.entity;

/** 职业发展建议：内容 + 来源（大模型或规则生成） */
public class Advice {

    private final String content;
    private final String source;
    /** 大模型调用失败的原因，调用成功时为空 */
    private final String failReason;

    public Advice(String content, String source, String failReason) {
        this.content = content;
        this.source = source;
        this.failReason = failReason;
    }

    public String getContent() {
        return content;
    }

    public String getSource() {
        return source;
    }

    public String getFailReason() {
        return failReason;
    }
}
