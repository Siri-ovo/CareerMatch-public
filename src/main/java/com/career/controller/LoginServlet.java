package com.career.controller;

import com.career.entity.User;
import com.career.service.UserService;
import com.career.util.WebUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/** 登录：GET 显示登录页，POST 校验用户名和密码 */
@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    private static final String COOKIE_NAME = "rememberName";

    private final UserService userService = new UserService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        // 读取“记住用户名”的 Cookie，回填到用户名输入框
        if (req.getCookies() != null) {
            for (Cookie c : req.getCookies()) {
                if (COOKIE_NAME.equals(c.getName())) {
                    req.setAttribute("rememberName", URLDecoder.decode(c.getValue(), StandardCharsets.UTF_8));
                }
            }
        }
        req.setAttribute("redirect", WebUtil.getString(req, "redirect"));
        WebUtil.forward(req, resp, "login");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String username = WebUtil.getString(req, "username");
        String password = req.getParameter("password");
        String redirect = WebUtil.getString(req, "redirect");

        User user;
        try {
            user = userService.login(username, password);
        } catch (IllegalArgumentException e) {
            // 连续输错被锁定
            req.setAttribute("error", e.getMessage());
            req.setAttribute("rememberName", username);
            req.setAttribute("redirect", redirect);
            WebUtil.forward(req, resp, "login");
            return;
        }
        if (user == null) {
            req.setAttribute("error", "用户名或密码错误");
            req.setAttribute("rememberName", username);
            req.setAttribute("redirect", redirect);
            WebUtil.forward(req, resp, "login");
            return;
        }

        // 登录成功后更换会话编号，防止登录前被别人拿到的会话编号继续有效（会话固定攻击）
        req.getSession();
        req.changeSessionId();
        req.getSession().setAttribute("loginUser", user);

        // 勾选“记住用户名”时保存 7 天，否则删除 Cookie。Cookie 值不能直接放中文，先编码
        Cookie cookie = new Cookie(COOKIE_NAME, URLEncoder.encode(username, StandardCharsets.UTF_8));
        cookie.setPath(req.getContextPath() + "/");
        cookie.setHttpOnly(true);
        cookie.setAttribute("SameSite", "Lax");
        cookie.setMaxAge(req.getParameter("remember") != null ? 7 * 24 * 3600 : 0);
        resp.addCookie(cookie);

        // 管理员还在用默认密码时提醒修改
        if (user.isAdmin() && UserService.DEFAULT_ADMIN_PASSWORD.equals(password)) {
            WebUtil.flash(req, "你正在使用默认密码 admin123，请尽快到“个人中心”修改");
        }

        // 只允许跳回本项目内的地址，防止 redirect 参数被改成外部网站
        if (WebUtil.isSafeRedirect(req, redirect)) {
            resp.sendRedirect(redirect);
        } else if (user.isAdmin()) {
            WebUtil.redirect(req, resp, "/admin/stats");
        } else {
            WebUtil.redirect(req, resp, "/index");
        }
    }
}
