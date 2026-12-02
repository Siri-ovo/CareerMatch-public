package com.career.filter;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.nio.charset.StandardCharsets;

/**
 * 安全过滤器，做两件事：
 *
 * 1. 加安全响应头：
 *    X-Frame-Options: DENY          禁止别的网站用 iframe 嵌入本站页面（防点击劫持）
 *    X-Content-Type-Options: nosniff 禁止浏览器猜测文件类型
 *
 * 2. 防 CSRF（跨站请求伪造）：
 *    每个会话生成一个随机令牌 csrfToken，所有表单都用隐藏字段 _csrf 带上它。
 *    POST 请求到达时比较表单中的令牌和会话中的令牌，不一致就拒绝。
 *    别的网站可以诱导浏览器向本站提交表单（浏览器会自动带上本站的 Cookie），
 *    但它读不到本站页面里的令牌，所以伪造的请求会被拦下。
 */
public class SecurityFilter implements Filter {

    public static final String TOKEN_NAME = "csrfToken";

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;

        resp.setHeader("X-Frame-Options", "DENY");
        resp.setHeader("X-Content-Type-Options", "nosniff");
        resp.setHeader("Referrer-Policy", "same-origin");

        // 样式和脚本文件不需要令牌，直接放行
        String path = req.getServletPath();
        if (path.startsWith("/css/") || path.startsWith("/js/")) {
            chain.doFilter(request, response);
            return;
        }

        HttpSession session = req.getSession();
        String token = (String) session.getAttribute(TOKEN_NAME);
        if (token == null) {
            token = newToken();
            session.setAttribute(TOKEN_NAME, token);
        }

        if ("POST".equals(req.getMethod())) {
            // 普通表单从参数 _csrf 取，Ajax 请求也可以放在请求头 X-CSRF-Token 中
            String sent = req.getParameter("_csrf");
            if (sent == null) {
                sent = req.getHeader("X-CSRF-Token");
            }
            if (sent == null || !MessageDigest.isEqual(
                    sent.getBytes(StandardCharsets.UTF_8), token.getBytes(StandardCharsets.UTF_8))) {
                resp.sendError(HttpServletResponse.SC_FORBIDDEN, "页面停留时间过长或请求来源不可信，请刷新页面后重新提交");
                return;
            }
        }
        chain.doFilter(request, response);
    }

    private String newToken() {
        byte[] bytes = new byte[24];
        new SecureRandom().nextBytes(bytes);
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }
}
