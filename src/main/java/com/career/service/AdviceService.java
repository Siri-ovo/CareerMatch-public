package com.career.service;

import com.career.entity.Advice;
import com.career.entity.Job;
import com.career.entity.MatchRecord;
import com.career.entity.Profile;
import com.career.util.AppConfig;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.net.ConnectException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.time.Duration;
import java.util.Set;

/**
 * 职业发展建议。
 * 优先调用本地 Ollama 大模型生成建议；大模型没有启动、超时或返回错误时，
 * 改用根据匹配分项生成的规则建议，保证功能始终可用。
 */
public class AdviceService {

    public Advice advise(Profile p, MatchRecord r) {
        String prompt = buildPrompt(p, r);
        try {
            String text = callOllama(prompt);
            return new Advice(text, "大模型 " + AppConfig.get("ollama.model"), "");
        } catch (ConnectException e) {
            return new Advice(ruleAdvice(p, r), "规则生成", "连接不上大模型服务，请检查 Ollama 是否启动");
        } catch (HttpTimeoutException e) {
            return new Advice(ruleAdvice(p, r), "规则生成", "大模型响应超时");
        } catch (Exception e) {
            String reason = e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage();
            return new Advice(ruleAdvice(p, r), "规则生成", reason);
        }
    }

    private String callOllama(String prompt) throws Exception {
        int timeout = AppConfig.getInt("ollama.timeoutSeconds", 60);
        HttpClient client = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(3))
                .build();

        JsonObject body = new JsonObject();
        body.addProperty("model", AppConfig.get("ollama.model"));
        body.addProperty("prompt", prompt);
        body.addProperty("stream", false);
        // qwen3 默认会先输出思考过程，关闭后直接返回答案（部分版本的 qwen3 关不掉，见下面的处理）
        body.addProperty("think", false);
        // 限制上下文长度。Ollama 默认按模型的最大上下文分配显存，提示词只有一千多字，4096 足够
        JsonObject options = new JsonObject();
        options.addProperty("num_ctx", AppConfig.getInt("ollama.numCtx", 4096));
        body.add("options", options);

        HttpRequest request = HttpRequest.newBuilder(URI.create(AppConfig.get("ollama.url")))
                .timeout(Duration.ofSeconds(timeout))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body.toString()))
                .build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) {
            throw new RuntimeException("大模型服务返回状态码 " + response.statusCode());
        }
        String text = JsonParser.parseString(response.body()).getAsJsonObject().get("response").getAsString();
        // 有的 qwen3 版本总会先输出思考过程，而且只有结尾的 </think> 标记，
        // 所以取最后一个 </think> 之后的内容作为答案
        int end = text.lastIndexOf("</think>");
        if (end >= 0) {
            text = text.substring(end + "</think>".length());
        }
        // 页面按纯文本显示，去掉模型仍可能输出的 Markdown 标题、加粗符号和字数说明
        text = text.replaceAll("(?m)^\\s*#{1,6}\\s*", "")
                .replace("**", "")
                .replaceAll("[（(]\\s*字数[:：]?\\s*\\d+\\s*字?\\s*[)）]", "")
                .trim();
        if (text.isEmpty()) {
            throw new RuntimeException("大模型返回内容为空");
        }
        return text;
    }

    private String buildPrompt(Profile p, MatchRecord r) {
        Job j = r.getJob();
        String desc = j.getDescription() == null ? "" : j.getDescription();
        if (desc.length() > 800) {
            desc = desc.substring(0, 800);
        }
        return "你是大学生职业规划顾问。请根据学生画像和真实岗位信息，用中文给出简洁的发展建议，"
                + "分为“匹配优势”“主要差距”“一个月学习计划（按周）”“简历建议”四部分，总字数 400 字以内，"
                + "只依据下面给出的信息，不要编造岗位没有提到的要求。"
                + "输出纯文本，不要使用 #、* 等 Markdown 符号，结尾不要注明字数。\n\n"
                + "【学生画像】专业：" + p.getMajor() + "；学历：" + p.getDegree() + "；技能：" + p.getSkills()
                + "；意向方向：" + p.getDirection() + "；期望城市：" + p.getCity()
                + "；期望月薪：" + p.getExpectSalary() + "K\n"
                + "【岗位】" + j.getJobName() + "，" + j.getCompanyName() + "，" + j.getAreaName()
                + "，" + j.getSalaryText() + "，学历要求" + j.getDegreeName() + "，专业要求" + j.getMajor() + "\n"
                + "【岗位描述】" + desc + "\n"
                + "【系统匹配结果】总分 " + r.getTotalScore() + "；已具备技能：" + r.getMatchedSkills()
                + "；缺少技能：" + r.getMissingSkills();
    }

    /** 规则建议：根据各分项得分和缺少的技能拼出建议 */
    private String ruleAdvice(Profile p, MatchRecord r) {
        Job j = r.getJob();
        StringBuilder sb = new StringBuilder();

        sb.append("一、匹配优势\n");
        int strengths = 0;
        if (r.getSkillScore() >= 80 && !r.getMatchedSkills().isEmpty()) {
            sb.append("· 已具备岗位要求的技能：").append(String.join("、", r.getMatchedSkillSet())).append("。\n");
            strengths++;
        }
        if (r.getMajorScore() == 100) {
            sb.append("· 专业与岗位要求一致。\n");
            strengths++;
        }
        if (r.getDegreeScore() == 100) {
            sb.append("· 学历满足“").append(j.getDegreeName()).append("”的要求。\n");
            strengths++;
        }
        if (r.getCityScore() >= 90) {
            sb.append("· 工作地点符合期望。\n");
            strengths++;
        }
        if (strengths == 0) {
            sb.append("· 各项匹配度都不高，建议把它作为了解行业的参考岗位。\n");
        }

        sb.append("\n二、主要差距\n");
        Set<String> missing = r.getMissingSkillSet();
        if (!missing.isEmpty()) {
            sb.append("· 岗位要求但画像中没有的技能：").append(String.join("、", missing)).append("。\n");
        }
        if (r.getMajorScore() == 0) {
            sb.append("· 专业不在岗位要求范围内（要求：").append(j.getMajor()).append("），需要用项目经历证明能力。\n");
        }
        if (r.getDegreeScore() == 0) {
            sb.append("· 学历低于岗位要求（").append(j.getDegreeName()).append("）。\n");
        }
        if (r.getSalaryScore() < 100 && p.getExpectSalary() > 0 && j.getSalaryHigh() > 0) {
            sb.append("· 期望月薪 ").append(p.getExpectSalary()).append("K 高于岗位范围 ")
                    .append(j.getSalaryText()).append("。\n");
        }
        if (missing.isEmpty() && r.getMajorScore() != 0 && r.getDegreeScore() != 0) {
            sb.append("· 没有明显的硬性差距。\n");
        }

        sb.append("\n三、一个月学习计划\n");
        String[] skills = missing.toArray(new String[0]);
        if (skills.length == 0) {
            sb.append("· 第 1 周：精读岗位描述，整理岗位关键词。\n")
                    .append("· 第 2~3 周：做一个与岗位业务相关的小项目。\n")
                    .append("· 第 4 周：完善项目文档，准备面试讲解。\n");
        } else {
            sb.append("· 第 1 周：学习 ").append(skills[0]).append(" 的基础知识，完成入门练习。\n");
            if (skills.length > 1) {
                sb.append("· 第 2 周：学习 ").append(skills[1]).append(" 的基础知识，完成入门练习。\n");
            } else {
                sb.append("· 第 2 周：把 ").append(skills[0]).append(" 和已掌握的技能结合起来做练习。\n");
            }
            sb.append("· 第 3 周：做一个用到上述技能、贴近“").append(j.getJobName()).append("”工作内容的小项目。\n");
            sb.append("· 第 4 周：整理项目文档和截图，准备两分钟的项目讲解。\n");
        }

        sb.append("\n四、简历建议\n");
        sb.append("· 把与岗位重合的技能和项目经历放在简历前半部分。\n");
        sb.append("· 用岗位描述中的关键词改写项目描述，写清楚自己负责的部分和结果。\n");
        return sb.toString();
    }
}
