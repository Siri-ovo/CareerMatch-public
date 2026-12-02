package com.career.controller;

import com.career.entity.MatchRecord;
import com.career.entity.Profile;
import com.career.entity.User;
import com.career.service.MatchService;
import com.career.service.ProfileService;
import com.career.util.WebUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

/**
 * 职业匹配。
 * POST：执行一次匹配，保存结果后重定向到 GET，刷新页面不会重复匹配；
 * GET：显示某个批次的匹配结果，不带 batch 参数时显示最近一次。
 */
@WebServlet("/user/match")
public class MatchServlet extends HttpServlet {

    private final MatchService matchService = new MatchService();
    private final ProfileService profileService = new ProfileService();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        User user = WebUtil.loginUser(req);
        Profile profile = profileService.get(user.getId());
        if (!profile.isReadyForMatch()) {
            WebUtil.flash(req, "请先填写职业画像：至少填写意向方向或技能");
            WebUtil.redirect(req, resp, "/user/profile");
            return;
        }
        String batchNo = matchService.match(profile);
        WebUtil.redirect(req, resp, "/user/match?batch=" + batchNo);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User user = WebUtil.loginUser(req);
        String batchNo = WebUtil.getString(req, "batch");
        if (batchNo.isEmpty()) {
            List<String> batches = matchService.findBatchNos(user.getId());
            if (batches.isEmpty()) {
                WebUtil.flash(req, "还没有匹配记录，填写画像后点击“开始匹配”");
                WebUtil.redirect(req, resp, "/user/profile");
                return;
            }
            batchNo = batches.get(0);
        }
        // 查询时带上 userId，用户改地址栏中的 batch 也看不到别人的记录
        List<MatchRecord> records = matchService.findByBatch(user.getId(), batchNo);
        req.setAttribute("records", records);
        req.setAttribute("batchNo", batchNo);
        req.setAttribute("profile", profileService.get(user.getId()));
        WebUtil.forward(req, resp, "matchResult");
    }
}
