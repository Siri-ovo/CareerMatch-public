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

/** 注册：成功后直接登录并进入职业画像页 */
@WebServlet("/register")
public class RegisterServlet extends HttpServlet {

    private final UserService userService = new UserService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        WebUtil.forward(req, resp, "register");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String username = WebUtil.getString(req, "username");
        try {
            User user = userService.register(username, req.getParameter("password"), req.getParameter("confirm"));
            req.getSession();
            req.changeSessionId();
            req.getSession().setAttribute("loginUser", user);
            WebUtil.flash(req, "注册成功，请先填写职业画像");
            WebUtil.redirect(req, resp, "/user/profile");
        } catch (IllegalArgumentException e) {
            req.setAttribute("error", e.getMessage());
            req.setAttribute("username", username);
            WebUtil.forward(req, resp, "register");
        }
    }
}
