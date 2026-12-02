package com.career.controller;

import com.career.entity.Profile;
import com.career.entity.User;
import com.career.service.ProfileService;
import com.career.util.SkillDict;
import com.career.util.WebUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/** 职业画像：GET 显示表单，POST 保存 */
@WebServlet("/user/profile")
public class ProfileServlet extends HttpServlet {

    private final ProfileService profileService = new ProfileService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User user = WebUtil.loginUser(req);
        Profile profile = profileService.get(user.getId());
        req.setAttribute("profile", profile);
        // 显示系统能识别出的技能，让用户知道哪些技能会参与匹配
        req.setAttribute("recognized", SkillDict.extractUserSkills(profile.getSkills()));
        WebUtil.forward(req, resp, "profile");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User user = WebUtil.loginUser(req);
        Profile p = new Profile();
        p.setUserId(user.getId());
        p.setMajor(WebUtil.getString(req, "major"));
        p.setDegree(WebUtil.getString(req, "degree"));
        p.setSkills(WebUtil.getString(req, "skills"));
        p.setDirection(WebUtil.getString(req, "direction"));
        p.setCity(WebUtil.getString(req, "city"));
        p.setExpectSalary(WebUtil.getDouble(req, "expectSalary", 0));
        try {
            profileService.save(p);
            WebUtil.flash(req, "职业画像已保存");
            WebUtil.redirect(req, resp, "/user/profile");
        } catch (IllegalArgumentException e) {
            // 校验失败时转发回表单，用户填过的内容保留
            req.setAttribute("error", e.getMessage());
            req.setAttribute("profile", p);
            req.setAttribute("recognized", SkillDict.extractUserSkills(p.getSkills()));
            WebUtil.forward(req, resp, "profile");
        }
    }
}
