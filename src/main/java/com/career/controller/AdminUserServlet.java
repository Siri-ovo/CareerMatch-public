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

/** 管理员维护用户：GET 列表；POST 根据 action 参数修改角色或删除 */
@WebServlet("/admin/users")
public class AdminUserServlet extends HttpServlet {

    private final UserService userService = new UserService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("users", userService.findAll());
        WebUtil.forward(req, resp, "admin/users");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        User me = WebUtil.loginUser(req);
        int targetId = WebUtil.getInt(req, "id", 0);
        String action = WebUtil.getString(req, "action");
        try {
            if ("delete".equals(action)) {
                userService.delete(me.getId(), targetId);
                WebUtil.flash(req, "用户已删除");
            } else if ("role".equals(action)) {
                userService.changeRole(me.getId(), targetId, WebUtil.getString(req, "role"));
                WebUtil.flash(req, "角色已修改");
            }
        } catch (IllegalArgumentException e) {
            WebUtil.flash(req, e.getMessage());
        }
        WebUtil.redirect(req, resp, "/admin/users");
    }
}
