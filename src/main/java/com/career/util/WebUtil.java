package com.career.util;

import com.career.entity.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/** Servlet 中反复用到的几个小方法 */
public class WebUtil {

    /** 转发到 WEB-INF/jsp 下的页面，name 不带 .jsp，例如 "jobList" 或 "admin/users" */
    public static void forward(HttpServletRequest req, HttpServletResponse resp, String name)
            throws ServletException, IOException {
        req.getRequestDispatcher("/WEB-INF/jsp/" + name + ".jsp").forward(req, resp);
    }

    /** 重定向到本项目内的地址，path 以 / 开头，例如 "/jobs" */
    public static void redirect(HttpServletRequest req, HttpServletResponse resp, String path) throws IOException {
        resp.sendRedirect(req.getContextPath() + path);
    }

    /**
     * 保存一条提示信息到 Session，重定向后的页面显示一次就删除。
     * 提交表单后用重定向跳转，刷新页面不会重复提交，但 request 中的数据会丢失，所以提示信息放 Session。
     */
    public static void flash(HttpServletRequest req, String message) {
        req.getSession().setAttribute("flash", message);
    }

    /**
     * 跳转地址是否安全：只允许本项目内的路径。
     * 以 // 开头的地址浏览器会当成别的网站；反斜杠会被浏览器换成 /，所以 /\evil.com 也等于 //evil.com；
     * 回车换行可能被用来伪造响应头。这几种都拒绝，防止登录后被带到钓鱼网站（开放重定向漏洞）。
     */
    public static boolean isSafeRedirect(HttpServletRequest req, String url) {
        if (url == null || url.isEmpty()) {
            return false;
        }
        if (url.startsWith("//") || url.contains("\\") || url.contains("\r") || url.contains("\n")) {
            return false;
        }
        return url.startsWith(req.getContextPath() + "/");
    }

    /** 是否为 Ajax 请求：fav.js 发请求时会带上 X-Requested-With 请求头 */
    public static boolean isAjax(HttpServletRequest req) {
        return "XMLHttpRequest".equals(req.getHeader("X-Requested-With"));
    }

    public static User loginUser(HttpServletRequest req) {
        return (User) req.getSession().getAttribute("loginUser");
    }

    public static int getInt(HttpServletRequest req, String name, int defaultValue) {
        try {
            return Integer.parseInt(req.getParameter(name).trim());
        } catch (Exception e) {
            return defaultValue;
        }
    }

    /**
     * 取小数参数。Double.parseDouble 能解析出 "NaN" 和 "Infinity"，
     * 这两个值存进数据库会报错，和其他非法输入一样按默认值处理。
     */
    public static double getDouble(HttpServletRequest req, String name, double defaultValue) {
        try {
            double value = Double.parseDouble(req.getParameter(name).trim());
            return Double.isFinite(value) ? value : defaultValue;
        } catch (Exception e) {
            return defaultValue;
        }
    }

    /** 取参数并去掉首尾空格，参数不存在时返回空串 */
    public static String getString(HttpServletRequest req, String name) {
        String value = req.getParameter(name);
        return value == null ? "" : value.trim();
    }
}
