package com.career.controller;

import com.career.entity.MatchRecord;
import com.career.entity.User;
import com.career.service.MatchService;
import com.career.util.WebUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** 匹配历史：GET 按批次列出，POST 删除一个批次 */
@WebServlet("/user/history")
public class HistoryServlet extends HttpServlet {

    private final MatchService matchService = new MatchService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User user = WebUtil.loginUser(req);
        // 键是批次号，值是这一批的结果；LinkedHashMap 保持批次的时间顺序
        Map<String, List<MatchRecord>> history = new LinkedHashMap<>();
        for (String batchNo : matchService.findBatchNos(user.getId())) {
            history.put(batchNo, matchService.findByBatch(user.getId(), batchNo));
        }
        req.setAttribute("history", history);
        WebUtil.forward(req, resp, "history");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        User user = WebUtil.loginUser(req);
        matchService.deleteBatch(user.getId(), WebUtil.getString(req, "batch"));
        WebUtil.flash(req, "已删除该次匹配记录");
        WebUtil.redirect(req, resp, "/user/history");
    }
}
