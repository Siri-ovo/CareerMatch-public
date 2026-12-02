package com.career.controller;

import com.career.entity.Job;
import com.career.entity.JobQuery;
import com.career.listener.AppInitListener;
import com.career.service.JobService;
import com.career.util.WebUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * 管理员维护岗位。一个 Servlet 映射三个地址，用 getServletPath() 区分：
 * /admin/jobs        岗位列表（GET）
 * /admin/job/edit    新增或编辑表单（GET 显示，POST 保存）
 * /admin/job/delete  删除（POST）
 */
@WebServlet({"/admin/jobs", "/admin/job/edit", "/admin/job/delete"})
public class AdminJobServlet extends HttpServlet {

    private final JobService jobService = new JobService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if ("/admin/job/edit".equals(req.getServletPath())) {
            int id = WebUtil.getInt(req, "id", 0);
            Job job = id == 0 ? new Job() : jobService.findById(id);
            if (job == null) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND, "岗位不存在");
                return;
            }
            req.setAttribute("job", job);
            WebUtil.forward(req, resp, "admin/jobForm");
            return;
        }
        if ("/admin/job/delete".equals(req.getServletPath())) {
            // 删除必须用 POST，GET 访问时回到列表
            WebUtil.redirect(req, resp, "/admin/jobs");
            return;
        }

        JobQuery query = new JobQuery();
        query.setKeyword(req.getParameter("keyword"));
        req.setAttribute("query", query);
        req.setAttribute("pageBean", jobService.findPage(query, WebUtil.getInt(req, "page", 1)));
        WebUtil.forward(req, resp, "admin/jobList");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if ("/admin/job/delete".equals(req.getServletPath())) {
            jobService.delete(WebUtil.getInt(req, "id", 0));
            WebUtil.flash(req, "岗位已删除");
            WebUtil.redirect(req, resp, "/admin/jobs");
            return;
        }

        Job job = new Job();
        job.setId(WebUtil.getInt(req, "id", 0));
        job.setJobName(WebUtil.getString(req, "jobName"));
        job.setCompanyName(WebUtil.getString(req, "companyName"));
        job.setAreaName(WebUtil.getString(req, "areaName"));
        job.setSalaryLow(WebUtil.getDouble(req, "salaryLow", 0));
        job.setSalaryHigh(WebUtil.getDouble(req, "salaryHigh", 0));
        job.setDegreeName(WebUtil.getString(req, "degreeName"));
        job.setMajor(WebUtil.getString(req, "major"));
        job.setCategory(WebUtil.getString(req, "category"));
        job.setCompanyType(WebUtil.getString(req, "companyType"));
        job.setCompanySize(WebUtil.getString(req, "companySize"));
        job.setDescription(WebUtil.getString(req, "description"));
        try {
            jobService.save(job);
            // 新增的岗位可能带来新的省份或类别，刷新下拉框选项
            AppInitListener.refreshOptions(getServletContext());
            WebUtil.flash(req, job.getId() == 0 ? "岗位已新增" : "岗位已修改");
            WebUtil.redirect(req, resp, "/admin/jobs");
        } catch (IllegalArgumentException e) {
            req.setAttribute("error", e.getMessage());
            req.setAttribute("job", job);
            WebUtil.forward(req, resp, "admin/jobForm");
        }
    }
}
