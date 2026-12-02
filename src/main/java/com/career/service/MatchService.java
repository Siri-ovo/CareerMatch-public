package com.career.service;

import com.career.dao.JobDao;
import com.career.dao.MatchRecordDao;
import com.career.dao.impl.JobDaoImpl;
import com.career.dao.impl.MatchRecordDaoImpl;
import com.career.entity.Job;
import com.career.entity.MatchRecord;
import com.career.entity.Profile;
import com.career.util.SkillDict;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 职业匹配业务，系统的核心算法。
 *
 * 总分 = 0.25×方向分 + 0.30×技能分 + 0.15×专业分 + 0.10×城市分 + 0.10×学历分 + 0.10×薪资分
 * 每个分项都在 0 到 100 之间，所以总分也在 0 到 100 之间。
 * 技能占的权重最大，因为它最能说明学生能否胜任岗位；意向方向其次，它决定岗位是不是学生想做的。
 */
public class MatchService {

    public static final int TOP_N = 10;

    private static final double W_DIRECTION = 0.25;
    private static final double W_SKILL = 0.30;
    private static final double W_MAJOR = 0.15;
    private static final double W_CITY = 0.10;
    private static final double W_DEGREE = 0.10;
    private static final double W_SALARY = 0.10;

    private final JobDao jobDao = new JobDaoImpl();
    private final MatchRecordDao recordDao = new MatchRecordDaoImpl();

    /**
     * 执行一次匹配：
     * 1. 用 SQL 粗筛出期望省份和“全国”的岗位；
     * 2. 在内存中逐个岗位打分；
     * 3. 按总分排序，跳过同名、同薪资、同学历要求的重复岗位（同一公司多个分公司会发布相同岗位），
     *    取前 10 个保存为一个批次。
     * 返回本次的批次号。
     */
    public String match(Profile profile) {
        if (!profile.isReadyForMatch()) {
            throw new IllegalArgumentException("请先完善职业画像：至少填写意向方向或技能");
        }
        List<Job> candidates = jobDao.findCandidates(profile.getCity());
        List<MatchRecord> scored = new ArrayList<>();
        for (Job job : candidates) {
            scored.add(score(profile, job));
        }
        // 总分相同时，技能分高的排在前面
        scored.sort(Comparator.comparingInt(MatchRecord::getTotalScore)
                .thenComparingInt(MatchRecord::getSkillScore).reversed());

        String batchNo = new SimpleDateFormat("yyyyMMddHHmmssSSS").format(new Date());
        List<MatchRecord> top = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        for (MatchRecord r : scored) {
            Job j = r.getJob();
            String key = j.getJobName().toLowerCase() + "|" + j.getSalaryLow() + "|" + j.getSalaryHigh()
                    + "|" + j.getDegreeName();
            // Set.add 返回 false 说明已经有同样的岗位，跳过
            if (seen.add(key)) {
                top.add(r);
            }
            if (top.size() == TOP_N) {
                break;
            }
        }
        for (MatchRecord r : top) {
            r.setUserId(profile.getUserId());
            r.setBatchNo(batchNo);
        }
        if (!top.isEmpty()) {
            recordDao.insertBatch(top);
        }
        return batchNo;
    }

    /** 计算一个画像和一个岗位的匹配结果。岗位详情页也调用它，显示“我与该岗位的匹配度” */
    public MatchRecord score(Profile p, Job job) {
        MatchRecord r = new MatchRecord();
        r.setJobId(job.getId());
        r.setJob(job);

        r.setDirectionScore(directionScore(p.getDirection(), job));
        scoreSkills(p.getSkills(), job, r);
        r.setMajorScore(majorScore(p.getMajor(), job.getMajor()));
        r.setCityScore(cityScore(p.getCity(), job.getAreaName()));
        r.setDegreeScore(degreeScore(p.getDegree(), job.getDegreeName()));
        r.setSalaryScore(salaryScore(p.getExpectSalary(), job.getSalaryLow(), job.getSalaryHigh()));

        double total = W_DIRECTION * r.getDirectionScore() + W_SKILL * r.getSkillScore()
                + W_MAJOR * r.getMajorScore() + W_CITY * r.getCityScore()
                + W_DEGREE * r.getDegreeScore() + W_SALARY * r.getSalaryScore();
        r.setTotalScore((int) Math.round(total));
        return r;
    }

    /**
     * 方向分：意向方向拆成若干个词（如 “Java开发, 软件开发”），逐词打分后求平均再乘 100。
     * 每个词：整个词出现在岗位名称或类别中记 1 分；
     *         否则把词再拆成小片段（英文单词、两个字的中文词），按出现在名称或类别中的片段比例给分，最多 0.8 分；
     *         只出现在岗位描述中记 0.5 分；三种情况取最高。
     * 例如 “Java开发” 拆成 “java” 和 “开发”，岗位 “JAVA软件工程师” 只含 “java”，记 0.5×0.8 = 0.4 分。
     */
    int directionScore(String direction, Job job) {
        List<String> terms = splitTerms(direction);
        if (terms.isEmpty()) {
            return 50;
        }
        String title = (job.getJobName() + " " + job.getCategory()).toLowerCase();
        String desc = job.getDescription() == null ? "" : job.getDescription().toLowerCase();
        double sum = 0;
        for (String t : terms) {
            if (title.contains(t)) {
                sum += 1;
                continue;
            }
            List<String> pieces = splitPieces(t);
            int hit = 0;
            for (String piece : pieces) {
                if (title.contains(piece)) {
                    hit++;
                }
            }
            double partial = pieces.isEmpty() ? 0 : 0.8 * hit / pieces.size();
            double inDesc = desc.contains(t) ? 0.5 : 0;
            sum += Math.max(partial, inDesc);
        }
        return (int) Math.round(sum / terms.size() * 100);
    }

    /**
     * 把一个方向词拆成小片段：英文和中文分开，四个字及以上的中文每两个字一段。
     * “java开发” → [java, 开发]；“软件开发” → [软件, 开发]；“运维” → [运维]
     */
    List<String> splitPieces(String term) {
        List<String> pieces = new ArrayList<>();
        Matcher m = Pattern.compile("[a-z0-9+#]+|[\u4e00-\u9fa5]+").matcher(term);
        while (m.find()) {
            String part = m.group();
            if (part.matches("[\u4e00-\u9fa5]{4,}")) {
                for (int i = 0; i + 2 <= part.length(); i += 2) {
                    pieces.add(part.substring(i, i + 2));
                }
            } else {
                pieces.add(part);
            }
        }
        return pieces;
    }

    /**
     * 技能分：以岗位要求的技能为基准。
     * 技能分 = 用户具备的岗位要求技能数 ÷ 岗位要求技能数 × 100
     * 缺少的技能 = 岗位要求的技能 − 用户具备的技能
     * 岗位描述中提取不出技能词时，无法判断，给 60 分。
     */
    void scoreSkills(String userSkillText, Job job, MatchRecord r) {
        Set<String> required = job.getRequiredSkillSet();
        Set<String> userSkills = SkillDict.extractUserSkills(userSkillText);
        if (required.isEmpty()) {
            r.setSkillScore(60);
            return;
        }
        Set<String> matched = new LinkedHashSet<>(required);
        matched.retainAll(userSkills);
        Set<String> missing = new LinkedHashSet<>(required);
        missing.removeAll(userSkills);

        r.setSkillScore((int) Math.round(matched.size() * 100.0 / required.size()));
        r.setMatchedSkills(String.join(",", matched));
        r.setMissingSkills(String.join(",", missing));
    }

    /** 专业分：岗位不限专业 80；岗位专业要求中包含用户专业 100；用户没填专业 50；否则 0 */
    int majorScore(String userMajor, String jobMajor) {
        if (jobMajor == null || jobMajor.isBlank()) {
            return 80;
        }
        if (userMajor == null || userMajor.isBlank()) {
            return 50;
        }
        // 岗位专业可能写成“计算机科学与技术 软件工程”，逐个比较，两边互相包含都算匹配
        for (String m : jobMajor.split("[\\s,，、/]+")) {
            if (!m.isEmpty() && (m.contains(userMajor) || userMajor.contains(m))) {
                return 100;
            }
        }
        return 0;
    }

    /** 城市分：省份相同 100；岗位面向全国 90；用户不限城市 80；否则 0 */
    int cityScore(String userCity, String jobArea) {
        if (userCity == null || userCity.isBlank()) {
            return 80;
        }
        if (userCity.equals(jobArea)) {
            return 100;
        }
        return "全国".equals(jobArea) ? 90 : 0;
    }

    /** 学历分：用户学历等级不低于岗位要求 100，否则 0；岗位不限学历 100；用户没填学历 60 */
    int degreeScore(String userDegree, String jobDegree) {
        int need = degreeLevel(jobDegree);
        if (need == 0) {
            return 100;
        }
        int have = degreeLevel(userDegree);
        if (have == 0) {
            return 60;
        }
        return have >= need ? 100 : 0;
    }

    /** 把学历换成等级：专科 1，本科 2，硕士 3，博士 4，不限或未知为 0 */
    static int degreeLevel(String degree) {
        if (degree == null) return 0;
        if (degree.startsWith("博士")) return 4;
        if (degree.startsWith("硕士")) return 3;
        if (degree.startsWith("本科")) return 2;
        if (degree.startsWith("专科")) return 1;
        return 0;
    }

    /**
     * 薪资分：用户没填期望或岗位薪资面议给 80 分。
     * 期望不超过岗位最高薪资给 100 分；超出时按超出比例扣分，超出一半及以上为 0 分。
     */
    int salaryScore(double expect, double low, double high) {
        if (expect <= 0 || high <= 0) {
            return 80;
        }
        if (expect <= high) {
            return 100;
        }
        double over = (expect - high) / expect;
        return (int) Math.max(0, Math.round(100 - over * 200));
    }

    /** 把意向方向拆成小写的词，例如 “Java开发, 后端” → [java开发, 后端] */
    private List<String> splitTerms(String text) {
        List<String> list = new ArrayList<>();
        if (text == null) {
            return list;
        }
        for (String s : text.split("[\\s,，、/;；]+")) {
            if (!s.isBlank()) {
                list.add(s.trim().toLowerCase());
            }
        }
        return list;
    }

    public List<String> findBatchNos(int userId) {
        return recordDao.findBatchNos(userId);
    }

    public List<MatchRecord> findByBatch(int userId, String batchNo) {
        List<MatchRecord> list = recordDao.findByBatch(userId, batchNo);
        // 匹配到的技能不入库，查询历史时根据岗位要求和缺少的技能还原出来
        for (MatchRecord r : list) {
            Job job = jobDao.findById(r.getJobId());
            if (job != null) {
                Set<String> matched = job.getRequiredSkillSet();
                matched.removeAll(SkillDict.split(r.getMissingSkills()));
                r.setMatchedSkills(String.join(",", matched));
            }
        }
        return list;
    }

    public void deleteBatch(int userId, String batchNo) {
        recordDao.deleteBatch(userId, batchNo);
    }
}
