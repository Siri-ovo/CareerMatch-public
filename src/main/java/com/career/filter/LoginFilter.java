package com.career.filter;

import com.career.entity.User;
import com.career.service.UserService;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * 登录过滤器：拦截 /user/* 和 /admin/*，没有登录就跳转到登录页。
 * 跳转时带上原来要访问的地址，登录成功后再回到那个页面。
 *
 * 会话中的 loginUser 是登录那一刻的快照。如果之后管理员修改了这个用户的角色或删除了他，
 * 快照不会自动变化。所以每次经过本过滤器都按编号重新查一次用户：
 * 用户已被删除就让会话失效；角色变了就用最新的信息替换会话中的旧对象。
 */
public class LoginFilter implements Filter {

    private final UserService userService = new UserService();

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;

        // getSession(false)：没有会话时返回 null，不新建会话
        HttpSession session = req.getSession(false);
        User sessionUser = session == null ? null : (User) session.getAttribute("loginUser");

        if (sessionUser != null) {
            User latest = userService.findById(sessionUser.getId());
            if (latest != null) {
                session.setAttribute("loginUser", latest);
                chain.doFilter(request, response);
                return;
            }
            // 账号已被管理员删除：让当前会话失效，按未登录处理
            session.invalidate();
            req.getSession().setAttribute("flash", "账号已被删除，请重新注册或联系管理员");
        }

        // Ajax 请求不能跳转到登录页，返回 401 让页面上的脚本自己处理
        if ("XMLHttpRequest".equals(req.getHeader("X-Requested-With"))) {
            resp.sendError(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }

        String target = req.getRequestURI();
        if (req.getQueryString() != null && "GET".equals(req.getMethod())) {
            target += "?" + req.getQueryString();
        }
        resp.sendRedirect(req.getContextPath() + "/login?redirect="
                + URLEncoder.encode(target, StandardCharsets.UTF_8));
    }
}
