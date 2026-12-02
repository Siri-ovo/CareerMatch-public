package com.career.controller;

import com.career.entity.User;
import com.career.service.UserService;
import com.career.util.WebUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/** 个人中心：GET 显示账号信息，POST 修改密码 */
@WebServlet("/user/account")
public class AccountServlet extends HttpServlet {

    private final UserService userService = new UserService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        WebUtil.forward(req, resp, "account");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User user = WebUtil.loginUser(req);
        try {
            userService.changePassword(user.getId(), req.getParameter("oldPassword"),
                    req.getParameter("newPassword"), req.getParameter("confirm"));
            // 密码改了，会话编号也换一个，之前可能泄露出去的会话编号随之作废
            req.changeSessionId();
            WebUtil.flash(req, "密码已修改");
            WebUtil.redirect(req, resp, "/user/account");
        } catch (IllegalArgumentException e) {
            req.setAttribute("error", e.getMessage());
            WebUtil.forward(req, resp, "account");
        }
    }
}
