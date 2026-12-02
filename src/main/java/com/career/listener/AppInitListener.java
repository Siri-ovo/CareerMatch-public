package com.career.listener;

import com.career.service.JobService;
import com.career.service.ProfileService;
import com.career.service.UserService;
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

/**
 * 应用启动监听器：Tomcat 部署本项目时执行一次。
 * 1. 没有管理员账号时创建默认管理员；
 * 2. 把下拉框要用的选项放进 application 域，所有页面都能直接读取，不用每次查数据库。
 */
@WebListener
public class AppInitListener implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        ServletContext app = sce.getServletContext();
        try {
            new UserService().ensureAdmin();
            refreshOptions(app);
        } catch (RuntimeException e) {
            // 数据库没有准备好时不让整个应用启动失败，页面访问数据库时会再显示错误
            app.log("初始化失败，请检查数据库配置：" + e.getMessage(), e);
        }
        app.setAttribute("jobDegrees", JobService.DEGREES);
        app.setAttribute("userDegrees", ProfileService.DEGREES);
    }

    /** 管理员新增或修改岗位后也调用它，让下拉框中的省份和类别保持最新 */
    public static void refreshOptions(ServletContext app) {
        JobService jobService = new JobService();
        app.setAttribute("areas", jobService.findAllAreas());
        app.setAttribute("categories", jobService.findTopCategories(60));
    }
}
