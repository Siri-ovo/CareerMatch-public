-- 大学生职业匹配与岗位推荐系统 建库建表脚本
-- 执行方式：mysql -uroot -p < sql/schema.sql

DROP DATABASE IF EXISTS career_match;
CREATE DATABASE career_match DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE career_match;

-- 用户表：role 取值 student（学生）或 admin（管理员）
CREATE TABLE user (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    username    VARCHAR(30)  NOT NULL UNIQUE,
    password    VARCHAR(100) NOT NULL COMMENT 'PBKDF2(盐, 明文) 的结果，格式 pbkdf2$迭代次数$十六进制',
    salt        CHAR(32)     NOT NULL,
    role        VARCHAR(10)  NOT NULL DEFAULT 'student',
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- 岗位表：数据来自国家大学生就业服务平台（NCSS）采集的真实岗位，薪资单位为千元/月
CREATE TABLE job (
    id           INT AUTO_INCREMENT PRIMARY KEY,
    job_code     VARCHAR(40)  UNIQUE COMMENT '原始数据中的岗位编号，手工新增的岗位为空',
    job_name     VARCHAR(100) NOT NULL,
    company_name VARCHAR(100) NOT NULL,
    area_name    VARCHAR(20)  NOT NULL COMMENT '省份，“全国”表示不限地区',
    salary_low   DECIMAL(5,1) NOT NULL DEFAULT 0,
    salary_high  DECIMAL(5,1) NOT NULL DEFAULT 0,
    degree_name  VARCHAR(20)  NOT NULL COMMENT '不限/专科及以上/本科及以上/硕士及以上/博士及以上',
    major        VARCHAR(255) NOT NULL DEFAULT '' COMMENT '专业要求，空串表示不限专业',
    required_skills VARCHAR(255) NOT NULL DEFAULT '' COMMENT '用技能词典从岗位名称和描述中提取的技能，逗号分隔',
    category     VARCHAR(30)  NOT NULL DEFAULT '' COMMENT '岗位类别',
    company_type VARCHAR(30)  NOT NULL DEFAULT '',
    company_size VARCHAR(20)  NOT NULL DEFAULT '',
    description  TEXT,
    source_url   VARCHAR(200) NOT NULL DEFAULT '',
    create_time  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_area (area_name),
    INDEX idx_category (category)
);

-- 职业画像表：每个用户一条
CREATE TABLE profile (
    user_id       INT PRIMARY KEY,
    major         VARCHAR(50)  NOT NULL DEFAULT '',
    degree        VARCHAR(10)  NOT NULL DEFAULT '' COMMENT '专科/本科/硕士/博士',
    skills        VARCHAR(255) NOT NULL DEFAULT '' COMMENT '多个技能用逗号或空格分隔',
    direction     VARCHAR(100) NOT NULL DEFAULT '' COMMENT '意向岗位方向，如 Java 开发',
    city          VARCHAR(20)  NOT NULL DEFAULT '' COMMENT '期望省份',
    expect_salary DECIMAL(5,1) NOT NULL DEFAULT 0 COMMENT '期望月薪，千元，0 表示不限',
    update_time   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES user(id) ON DELETE CASCADE
);

-- 收藏表
CREATE TABLE favorite (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    user_id     INT      NOT NULL,
    job_id      INT      NOT NULL,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_user_job (user_id, job_id),
    FOREIGN KEY (user_id) REFERENCES user(id) ON DELETE CASCADE,
    FOREIGN KEY (job_id)  REFERENCES job(id)  ON DELETE CASCADE
);

-- 匹配记录表：每次匹配保存得分最高的若干个岗位，同一次匹配的 batch_no 相同
CREATE TABLE match_record (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    user_id         INT          NOT NULL,
    job_id          INT          NOT NULL,
    batch_no        VARCHAR(20)  NOT NULL,
    total_score     INT          NOT NULL,
    direction_score INT          NOT NULL,
    skill_score     INT          NOT NULL,
    major_score     INT          NOT NULL,
    city_score      INT          NOT NULL,
    degree_score    INT          NOT NULL,
    salary_score    INT          NOT NULL,
    missing_skills  VARCHAR(255) NOT NULL DEFAULT '',
    create_time     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_user_batch (user_id, batch_no),
    FOREIGN KEY (user_id) REFERENCES user(id) ON DELETE CASCADE,
    FOREIGN KEY (job_id)  REFERENCES job(id)  ON DELETE CASCADE
);
