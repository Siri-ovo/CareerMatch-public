package com.career.controller;

import com.career.entity.Job;
import com.career.entity.Profile;
import com.career.entity.User;
import com.career.service.FavoriteService;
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

/** 岗位详情。已登录且填写了画像的用户，同时显示自己与该岗位的匹配度 */
@WebServlet("/job")
public class JobDetailServlet extends HttpServlet {

    private final JobService jobService = new JobService();
    private final FavoriteService favoriteService = new FavoriteService();
    private final ProfileService profileService = new ProfileService();
    private final MatchService matchService = new MatchService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Job job = jobService.findById(WebUtil.getInt(req, "id", 0));
        if (job == null) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND, "岗位不存在或已被删除");
            return;
        }
        req.setAttribute("job", job);

        User user = WebUtil.loginUser(req);
        if (user != null) {
            req.setAttribute("favorite", favoriteService.isFavorite(user.getId(), job.getId()));
            Profile profile = profileService.get(user.getId());
            if (profile.isReadyForMatch()) {
                req.setAttribute("match", matchService.score(profile, job));
            }
        }
        WebUtil.forward(req, resp, "jobDetail");
    }
}
