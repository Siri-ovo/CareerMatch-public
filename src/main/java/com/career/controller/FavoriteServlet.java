package com.career.controller;

import com.career.entity.User;
import com.career.service.FavoriteService;
import com.career.util.WebUtil;
import com.google.gson.JsonObject;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/** 收藏：GET 显示我的收藏，POST 收藏或取消收藏后回到原页面 */
@WebServlet("/user/favorites")
public class FavoriteServlet extends HttpServlet {

    private final FavoriteService favoriteService = new FavoriteService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User user = WebUtil.loginUser(req);
        req.setAttribute("jobs", favoriteService.findJobs(user.getId()));
        WebUtil.forward(req, resp, "favorites");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        User user = WebUtil.loginUser(req);
        int jobId = WebUtil.getInt(req, "jobId", 0);
        boolean nowFavorite = favoriteService.toggle(user.getId(), jobId);
        String message = nowFavorite ? "已加入收藏" : "已取消收藏";

        // Ajax 请求：返回 JSON，页面用 JavaScript 更新按钮，不刷新
        if (WebUtil.isAjax(req)) {
            JsonObject json = new JsonObject();
            json.addProperty("favorite", nowFavorite);
            json.addProperty("message", message);
            resp.setContentType("application/json;charset=UTF-8");
            resp.getWriter().write(json.toString());
            return;
        }

        // 普通表单提交：保存提示后重定向回原页面
        WebUtil.flash(req, message);

        // back 是表单中记录的来源页面，只接受本项目内的地址
        String back = WebUtil.getString(req, "back");
        if (WebUtil.isSafeRedirect(req, back)) {
            resp.sendRedirect(back);
        } else {
            WebUtil.redirect(req, resp, "/user/favorites");
        }
    }
}
