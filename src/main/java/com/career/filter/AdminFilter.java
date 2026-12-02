package com.career.filter;

import com.career.entity.User;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * 管理员过滤器：拦截 /admin/*。
 * 它排在 LoginFilter 后面，执行到这里时用户一定已经登录，只需要再判断角色。
 */
public class AdminFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;

        User user = (User) req.getSession().getAttribute("loginUser");
        if (user != null && user.isAdmin()) {
            chain.doFilter(request, response);
        } else {
            // 403：已登录但没有权限，由 web.xml 中配置的错误页显示
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, "只有管理员可以访问该页面");
        }
    }
}
