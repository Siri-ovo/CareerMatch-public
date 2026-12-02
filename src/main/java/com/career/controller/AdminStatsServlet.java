package com.career.controller;

import com.career.listener.OnlineUserListener;
import com.career.service.JobService;
import com.career.service.UserService;
import com.career.util.WebUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/** 管理员首页：岗位数据统计 */
@WebServlet("/admin/stats")
public class AdminStatsServlet extends HttpServlet {

    private final JobService jobService = new JobService();
    private final UserService userService = new UserService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("jobCount", jobService.countAll());
        req.setAttribute("userCount", userService.count());
        req.setAttribute("onlineCount", OnlineUserListener.getOnlineCount());
        req.setAttribute("areaStats", jobService.stat("area_name", 12));
        req.setAttribute("degreeStats", jobService.stat("degree_name", 10));
        req.setAttribute("categoryStats", jobService.stat("category", 12));
        WebUtil.forward(req, resp, "admin/stats");
    }
}
