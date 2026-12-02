package com.career.controller;

import com.career.entity.Job;
import com.career.entity.MatchRecord;
import com.career.entity.Profile;
import com.career.entity.User;
import com.career.service.AdviceService;
import com.career.service.JobService;
import com.career.service.MatchService;
import com.career.service.ProfileService;
import com.career.util.WebUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/** 针对某个岗位生成职业发展建议 */
@WebServlet("/user/advice")
public class AdviceServlet extends HttpServlet {

    private final JobService jobService = new JobService();
    private final ProfileService profileService = new ProfileService();
    private final MatchService matchService = new MatchService();
    private final AdviceService adviceService = new AdviceService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User user = WebUtil.loginUser(req);
        Job job = jobService.findById(WebUtil.getInt(req, "jobId", 0));
        if (job == null) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND, "岗位不存在或已被删除");
            return;
        }
        Profile profile = profileService.get(user.getId());
        if (!profile.isReadyForMatch()) {
            WebUtil.flash(req, "请先填写职业画像");
            WebUtil.redirect(req, resp, "/user/profile");
            return;
        }
        MatchRecord match = matchService.score(profile, job);
        req.setAttribute("job", job);
        req.setAttribute("match", match);
        req.setAttribute("advice", adviceService.advise(profile, match));
        WebUtil.forward(req, resp, "advice");
    }
}
