# 职途智配：大学生职业匹配与岗位推荐系统

Web 开发技术课程大作业。基于国家大学生就业服务平台的 5256 条真实岗位，根据学生的职业画像多维度打分，推荐匹配岗位，并指出缺少的技能。

## 技术栈

Servlet 6.1 + JSP + JSTL 3.0 + JDBC + MySQL 8，运行在 Tomcat 11（Jakarta EE），Maven 构建，Gson 解析 JSON。

## 运行步骤

需要 JDK 17 以上、Tomcat 11、MySQL 8 和 Maven。

1. 把 `src/main/resources/app.properties.example` 复制一份，改名为 `app.properties`，把其中的 `db.password` 改成本机 MySQL 的 root 密码。`app.properties` 不会上传到 GitHub。
2. 建库建表：`mysql -uroot -p < sql/schema.sql`（会先删除已有的 career_match 库）。
3. 导入岗位：`mysql -uroot -p --default-character-set=utf8mb4 career_match < sql/jobs_data.sql`，共 5256 个岗位，已含爬虫补抓的详情和提取出的技能。
   - `data/ncss_jobs_clean.jsonl` 是最早的 4974 条原始数据，用 `com.career.util.ImportJobs` 导入，只在从头重做数据时使用。
4. 在 IDEA 中用 Smart Tomcat 插件新建运行配置，Tomcat 选 11，Context path 填 `/CareerMatch`，启动后访问 http://localhost:8080/CareerMatch/
5. 默认管理员账号 `admin`，密码 `admin123`，首次启动时由 `AppInitListener` 自动创建。

## 项目结构（MVC + 三层）

```
com.career
├── entity      实体类（JavaBean）：User、Job、Profile、MatchRecord、PageBean、JobQuery、StatItem、Advice
├── dao         数据访问接口
│   └── impl    JDBC 实现，全部使用 PreparedStatement
├── service     业务逻辑：用户、岗位、画像、收藏、匹配算法、发展建议
├── controller  Servlet：接收请求、调用 Service、转发到 JSP
├── filter      EncodingFilter、SecurityFilter、LoginFilter、AdminFilter（顺序在 web.xml 中配置）
├── listener    AppInitListener：启动时创建管理员、加载下拉框选项；OnlineUserListener：在线人数
└── util        DBUtil、AppConfig、PasswordUtil、SkillDict、WebUtil、TextUtil、ImportJobs、NcssCrawler
webapp/WEB-INF/jsp   JSP 页面，放在 WEB-INF 下只能经 Servlet 转发访问
```

请求的流向：浏览器 → Filter → Servlet（controller）→ Service → DAO → MySQL，结果放进 request 域后转发到 JSP。

## 功能

| 模块 | 功能 | 用到的技术 |
|---|---|---|
| 用户 | 注册、登录、退出、记住用户名 | Session、Cookie、PBKDF2 加盐存储密码、changeSessionId |
| 权限 | 未登录访问 /user/*、/admin/* 跳转登录页，学生访问 /admin/* 返回 403 | Filter 链 |
| 岗位库 | 关键词、地区、学历、类别、最低月薪组合查询，分页 | 动态 SQL + 占位符、LIMIT 分页、JSTL |
| 职业画像 | 专业、学历、技能、意向方向、期望地区和月薪 | INSERT … ON DUPLICATE KEY UPDATE |
| 职业匹配 | 六项加权打分，取前 10，雷达图和分项条形图 | Service 层算法、批量插入、事务 |
| 匹配历史 | 按批次查看和删除 | 批次号分组 |
| 收藏 | 收藏、取消收藏 | 联表查询 |
| 发展建议 | 优先调用本地 Ollama 大模型，失败时改用规则生成 | java.net.http.HttpClient |
| 管理后台 | 岗位增删改、用户角色和删除、按地区/学历/类别统计 | GROUP BY、application 域 |

## 匹配算法

总分 = 0.25×方向 + 0.30×技能 + 0.15×专业 + 0.10×城市 + 0.10×学历 + 0.10×薪资，每项 0 到 100 分。

- 技能分 = 已具备的岗位要求技能数 ÷ 岗位要求技能数 × 100，缺少的技能 = 岗位要求技能 − 用户技能。岗位要求技能在导入时用技能词典（`SkillDict`）从岗位名称和描述中提取，提取前去掉描述中的“专业要求”“采集关键词”等元数据字段。
- 用 `NcssCrawler` 补抓详情页后，5256 个岗位中有 3437 个（65.4%）能提取出技能；其余岗位的技能分按 60 分处理。补抓之前只有 32% 的岗位能提取出技能，因为早期采集只保存了列表页摘要。
- 方向分：意向方向的每个词整体出现在岗位名称或类别中记 1；否则拆成英文单词和两字中文词，按出现比例最多记 0.8；只出现在描述中记 0.5；取平均。
- 用户技能有包含关系：会 MySQL 或 Oracle 视为会 SQL，会 Spring Boot 视为会 Spring。
- 同名、同薪资、同学历要求的岗位（多为同一公司各分公司发布）在结果中只保留一个。
- 专业、城市、学历、薪资的规则见 `MatchService` 中各方法的注释。

## 安全设计

| 风险 | 处理办法 | 代码位置 |
|---|---|---|
| SQL 注入 | 全部使用 PreparedStatement；统计时的列名用白名单检查 | `dao/impl`、`JobDaoImpl.countBy` |
| XSS | 用户输入和采集数据一律用 `<c:out>` 输出 | 所有 JSP |
| CSRF（跨站请求伪造） | 每个会话一个随机令牌，所有 POST 表单带隐藏字段 `_csrf`，不一致返回 403；会话 Cookie 设为 SameSite=Lax | `SecurityFilter`、`header.jspf`、`META-INF/context.xml` |
| 点击劫持 | 响应头 `X-Frame-Options: DENY` | `SecurityFilter` |
| 密码泄露 | PBKDF2WithHmacSHA256，随机盐，12 万轮；旧格式密码登录时自动升级 | `PasswordUtil` |
| 暴力破解 | 同一用户名连续输错 5 次锁定 5 分钟 | `UserService.login` |
| 用户名枚举 | 用户名不存在时也计算一次 PBKDF2，响应时间一致；提示语统一为“用户名或密码错误” | `UserService.login` |
| 会话固定 | 登录、注册、改密码后调用 `changeSessionId()`；会话编号只走 Cookie，且 HttpOnly | `LoginServlet`、`web.xml` |
| 权限变更不生效 | 每次访问 /user/*、/admin/* 都按编号重新读取用户，角色变化立即生效，被删除的用户会话立即失效 | `LoginFilter` |
| 开放重定向 | 登录后跳转只允许本项目内路径，拒绝 `//`、反斜杠和换行 | `WebUtil.isSafeRedirect` |
| 非法输入导致 500 | 服务端校验长度、选项白名单、薪资范围，拒绝 NaN 和 Infinity | `ProfileService`、`JobService`、`WebUtil.getDouble` |
| 默认密码 | 管理员用默认密码登录时提示修改；个人中心可改密码 | `LoginServlet`、`AccountServlet` |
| 强制退出 | 退出只接受带令牌的 POST | `LogoutServlet` |

## 大模型（可选）

`app.properties` 中配置 Ollama 地址和模型。本机没有 Ollama 时，可以把服务器的端口转发到本机：

```
ssh -N -L 127.0.0.1:11434:127.0.0.1:11434 用户名@服务器地址
```

作者使用实验室服务器上的 qwen3:4b，`deploy\4-连接服务器大模型.cmd` 负责转发，断线后 30 秒自动重连；它在 Windows 的“启动”文件夹里有快捷方式，登录后自动运行。服务器是容器，重启后要重新执行一次 `ollama serve`。

两个调用细节：

- 这个 qwen3:4b 版本总会先输出思考过程，`think=false` 关不掉，代码取最后一个 `</think>` 之后的内容作为答案，再去掉 Markdown 符号。一次建议约 12 到 18 秒，超时设为 90 秒。
- 请求里设置 `num_ctx=4096`。不设时 Ollama 按模型最大上下文 262144 分配，显存占用约 42 GB，设置后约 3.6 GB。

大模型不可用时，发展建议页会注明“规则生成”，其他功能不受影响。
