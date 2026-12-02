package com.career.controller;

import com.career.entity.Job;
import com.career.entity.JobQuery;
import com.career.entity.PageBean;
import com.career.entity.User;
import com.career.service.FavoriteService;
import com.career.service.JobService;
import com.career.util.WebUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/** 岗位库：多条件查询 + 分页。未登录也可以浏览 */
@WebServlet("/jobs")
public class JobListServlet extends HttpServlet {

    private final JobService jobService = new JobService();
    private final FavoriteService favoriteService = new FavoriteService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        JobQuery query = new JobQuery();
        query.setKeyword(req.getParameter("keyword"));
        query.setArea(req.getParameter("area"));
        query.setDegree(req.getParameter("degree"));
        query.setCategory(req.getParameter("category"));
        query.setMinSalary(WebUtil.getDouble(req, "minSalary", 0));

        PageBean<Job> pageBean = jobService.findPage(query, WebUtil.getInt(req, "page", 1));
        req.setAttribute("query", query);
        req.setAttribute("pageBean", pageBean);

        User user = WebUtil.loginUser(req);
        if (user != null) {
            req.setAttribute("favoriteIds", favoriteService.findJobIds(user.getId()));
        }
        WebUtil.forward(req, resp, "jobList");
    }
}
