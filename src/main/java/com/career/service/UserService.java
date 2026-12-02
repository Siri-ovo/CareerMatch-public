package com.career.service;

import com.career.dao.UserDao;
import com.career.dao.impl.UserDaoImpl;
import com.career.entity.User;
import com.career.util.PasswordUtil;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 用户业务：注册、登录、修改密码、管理员维护用户。
 * 业务规则（用户名格式、密码长度、能否删除自己等）都在这一层检查，
 * 检查不通过时抛出 IllegalArgumentException，由 Servlet 捕获后把提示信息显示到页面上。
 */
public class UserService {

    public static final String DEFAULT_ADMIN_PASSWORD = "admin123";

    /** 连续输错几次后锁定，锁定多长时间 */
    private static final int MAX_FAILS = 5;
    private static final long LOCK_MILLIS = 5 * 60 * 1000;

    /**
     * 登录失败记录，键是小写的用户名。
     * 放在内存中，所有请求共用；ConcurrentHashMap 保证多个请求同时修改时不出错。
     * 值数组：[0] 连续失败次数，[1] 锁定到期的时间戳。
     */
    private static final Map<String, long[]> FAILS = new ConcurrentHashMap<>();

    /** 用户名不存在时也算一次 PBKDF2，让响应时间与“密码错误”一致，避免通过耗时判断用户名是否存在 */
    private static final String DUMMY_SALT = PasswordUtil.newSalt();

    private final UserDao userDao = new UserDaoImpl();

    public User register(String username, String password, String confirm) {
        if (username == null || !username.matches("[A-Za-z0-9_\\u4e00-\\u9fa5]{3,20}")) {
            throw new IllegalArgumentException("用户名为 3 到 20 位的字母、数字、下划线或汉字");
        }
        checkPasswordRule(password, confirm);
        if (userDao.findByUsername(username) != null) {
            throw new IllegalArgumentException("用户名已被注册");
        }
        User user = new User();
        user.setUsername(username);
        user.setSalt(PasswordUtil.newSalt());
        user.setPassword(PasswordUtil.hash(user.getSalt(), password));
        user.setRole("student");
        user.setId(userDao.insert(user));
        return user;
    }

    /**
     * 登录成功返回用户，失败返回 null。
     * 用户名不存在和密码错误给出同样的结果，避免暴露哪些用户名已注册。
     * 同一用户名连续输错 5 次锁定 5 分钟，锁定期间抛出 IllegalArgumentException 说明原因。
     */
    public User login(String username, String password) {
        if (username == null || password == null || username.length() > 20 || password.length() > 64) {
            return null;
        }
        String key = username.trim().toLowerCase();
        long[] record = FAILS.get(key);
        if (record != null && record[1] > System.currentTimeMillis()) {
            long minutes = (record[1] - System.currentTimeMillis()) / 60000 + 1;
            throw new IllegalArgumentException("密码连续输错 " + MAX_FAILS + " 次，账号已锁定，请 " + minutes + " 分钟后再试");
        }

        User user = userDao.findByUsername(username.trim());
        if (user == null) {
            PasswordUtil.hash(DUMMY_SALT, password);
            recordFail(key);
            return null;
        }
        if (!PasswordUtil.matches(user.getSalt(), password, user.getPassword())) {
            recordFail(key);
            return null;
        }

        FAILS.remove(key);
        // 旧格式（单次 SHA-256）的密码在登录成功后升级为 PBKDF2，此时才拿得到明文
        if (PasswordUtil.needsUpgrade(user.getPassword())) {
            String salt = PasswordUtil.newSalt();
            userDao.updatePassword(user.getId(), PasswordUtil.hash(salt, password), salt);
        }
        return user;
    }

    private void recordFail(String key) {
        long[] record = FAILS.computeIfAbsent(key, k -> new long[2]);
        synchronized (record) {
            record[0]++;
            if (record[0] >= MAX_FAILS) {
                record[0] = 0;
                record[1] = System.currentTimeMillis() + LOCK_MILLIS;
            }
        }
    }

    /** 修改密码：先验证原密码，新密码要符合规则且不能与原密码相同 */
    public void changePassword(int userId, String oldPassword, String newPassword, String confirm) {
        User user = userDao.findById(userId);
        if (user == null || !PasswordUtil.matches(user.getSalt(), oldPassword, user.getPassword())) {
            throw new IllegalArgumentException("原密码不正确");
        }
        checkPasswordRule(newPassword, confirm);
        if (newPassword.equals(oldPassword)) {
            throw new IllegalArgumentException("新密码不能与原密码相同");
        }
        String salt = PasswordUtil.newSalt();
        userDao.updatePassword(userId, PasswordUtil.hash(salt, newPassword), salt);
    }

    private void checkPasswordRule(String password, String confirm) {
        // 限制最大长度，避免超长密码让 PBKDF2 计算占用过多时间
        if (password == null || password.length() < 6 || password.length() > 64) {
            throw new IllegalArgumentException("密码长度为 6 到 64 位");
        }
        if (!password.equals(confirm)) {
            throw new IllegalArgumentException("两次输入的密码不一致");
        }
    }

    /** 系统启动时调用：没有管理员账号时创建默认管理员 admin / admin123 */
    public void ensureAdmin() {
        if (userDao.findByUsername("admin") == null) {
            User admin = new User();
            admin.setUsername("admin");
            admin.setSalt(PasswordUtil.newSalt());
            admin.setPassword(PasswordUtil.hash(admin.getSalt(), DEFAULT_ADMIN_PASSWORD));
            admin.setRole("admin");
            userDao.insert(admin);
        }
    }

    public User findById(int id) {
        return userDao.findById(id);
    }

    public List<User> findAll() {
        return userDao.findAll();
    }

    public int count() {
        return userDao.count();
    }

    public void changeRole(int currentUserId, int targetId, String role) {
        if (currentUserId == targetId) {
            throw new IllegalArgumentException("不能修改自己的角色");
        }
        if (!"admin".equals(role) && !"student".equals(role)) {
            throw new IllegalArgumentException("角色只能是 admin 或 student");
        }
        userDao.updateRole(targetId, role);
    }

    public void delete(int currentUserId, int targetId) {
        if (currentUserId == targetId) {
            throw new IllegalArgumentException("不能删除自己");
        }
        userDao.delete(targetId);
    }
}
