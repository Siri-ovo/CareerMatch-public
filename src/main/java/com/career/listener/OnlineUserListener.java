package com.career.listener;

import jakarta.servlet.annotation.WebListener;
import jakarta.servlet.http.HttpSessionAttributeListener;
import jakarta.servlet.http.HttpSessionBindingEvent;
import jakarta.servlet.http.HttpSessionEvent;
import jakarta.servlet.http.HttpSessionListener;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 在线人数监听器。
 * “在线”指会话中保存了 loginUser 的用户，只打开网页没有登录的访客不算。
 * 登录时 Servlet 向会话放入 loginUser，触发 attributeAdded，记下会话编号；
 * 退出（invalidate）或 30 分钟超时后会话销毁，触发 sessionDestroyed，移除会话编号。
 */
@WebListener
public class OnlineUserListener implements HttpSessionListener, HttpSessionAttributeListener {

    /** 已登录会话的编号。多个请求会同时修改它，所以用线程安全的集合 */
    private static final Set<String> ONLINE = ConcurrentHashMap.newKeySet();

    public static int getOnlineCount() {
        return ONLINE.size();
    }

    @Override
    public void attributeAdded(HttpSessionBindingEvent event) {
        if ("loginUser".equals(event.getName())) {
            ONLINE.add(event.getSession().getId());
        }
    }

    @Override
    public void attributeRemoved(HttpSessionBindingEvent event) {
        if ("loginUser".equals(event.getName())) {
            ONLINE.remove(event.getSession().getId());
        }
    }

    @Override
    public void sessionDestroyed(HttpSessionEvent event) {
        ONLINE.remove(event.getSession().getId());
    }
}
