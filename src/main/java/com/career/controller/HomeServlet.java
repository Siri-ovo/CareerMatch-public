package com.career.controller;

import com.career.entity.Profile;
import com.career.entity.User;
import com.career.listener.OnlineUserListener;
import com.career.service.JobService;
import com.career.service.ProfileService;
import com.career.service.UserService;
import com.career.util.WebUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/** 首页。"" 表示项目根路径，访问 http://localhost:8080/CareerMatch/ 就进入这里 */
@WebServlet({"", "/index"})
public class HomeServlet extends HttpServlet {

    private final JobService jobService = new JobService();
    private final UserService userService = new UserService();
    private final ProfileService profileService = new ProfileService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("jobCount", jobService.countAll());
        req.setAttribute("userCount", userService.count());
        req.setAttribute("areaCount", jobService.findAllAreas().size());
        req.setAttribute("hotCategories", jobService.findTopCategories(16));
        req.setAttribute("onlineCount", OnlineUserListener.getOnlineCount());

        User user = WebUtil.loginUser(req);
        if (user != null) {
            Profile profile = profileService.get(user.getId());
            req.setAttribute("profileReady", profile.isReadyForMatch());
        }
        WebUtil.forward(req, resp, "index");
    }
}
