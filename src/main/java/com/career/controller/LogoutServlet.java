package com.career.controller;

import com.career.util.WebUtil;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

/**
 * 退出登录：销毁会话。
 * 只接受 POST（由 SecurityFilter 校验令牌）。如果用 GET，别的网站放一张
 * src 指向 /logout 的图片，用户打开那个网站时就会被迫退出。
 */
@WebServlet("/logout")
public class LogoutServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession session = req.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        WebUtil.redirect(req, resp, "/index");
    }

    /** 直接访问 /logout 不做任何操作，回到首页 */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        WebUtil.redirect(req, resp, "/index");
    }
}
