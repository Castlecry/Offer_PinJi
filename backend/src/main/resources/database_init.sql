-- 创建数据库
CREATE DATABASE IF NOT EXISTS newpj CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE newpj;

-- 1. 用户表
CREATE TABLE `users` (
  `id` int(11) NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `username` varchar(50) NOT NULL COMMENT '用户名',
  `password` varchar(255) NOT NULL COMMENT '密码（加密存储）',
  `role` varchar(20) DEFAULT 'user' COMMENT '用户角色：user-普通用户，admin-管理员',
  `email` varchar(100) DEFAULT NULL COMMENT '邮箱',
  `phone` varchar(20) DEFAULT NULL COMMENT '手机号',
  `avatar` varchar(255) DEFAULT NULL COMMENT '头像URL',
  `status` tinyint(1) DEFAULT 1 COMMENT '状态：1-正常，0-禁用',
  `created_at` timestamp DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` timestamp DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`),
  KEY `idx_role` (`role`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 2. 职位分类表
CREATE TABLE `job_categories` (
  `nid` int(11) NOT NULL AUTO_INCREMENT COMMENT '分类ID',
  `name` varchar(100) NOT NULL COMMENT '分类名称',
  `description` text COMMENT '分类描述',
  `sort_order` int(11) DEFAULT 0 COMMENT '排序',
  `status` tinyint(1) DEFAULT 1 COMMENT '状态：1-启用，0-禁用',
  `created_at` timestamp DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` timestamp DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`nid`),
  KEY `idx_status` (`status`),
  KEY `idx_sort` (`sort_order`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='职位分类表';

-- 3. 城市表
CREATE TABLE `cities` (
  `code` varchar(20) NOT NULL COMMENT '城市代码',
  `name` varchar(50) NOT NULL COMMENT '城市名称',
  `province` varchar(50) DEFAULT NULL COMMENT '省份',
  `country` varchar(50) DEFAULT '中国' COMMENT '国家',
  `status` tinyint(1) DEFAULT 1 COMMENT '状态：1-启用，0-禁用',
  `sort_order` int(11) DEFAULT 0 COMMENT '排序',
  `created_at` timestamp DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` timestamp DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`code`),
  KEY `idx_status` (`status`),
  KEY `idx_sort` (`sort_order`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='城市表';

-- 4. 招聘渠道表
CREATE TABLE `recruitment_channels` (
  `id` int(11) NOT NULL AUTO_INCREMENT COMMENT '渠道ID',
  `name` varchar(100) NOT NULL COMMENT '渠道名称',
  `description` text COMMENT '渠道描述',
  `status` tinyint(1) DEFAULT 1 COMMENT '状态：1-启用，0-禁用',
  `created_at` timestamp DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` timestamp DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='招聘渠道表';

-- 5. 职位表
CREATE TABLE `jobs` (
  `nid` int(11) NOT NULL AUTO_INCREMENT COMMENT '职位ID',
  `title` varchar(200) NOT NULL COMMENT '职位标题',
  `description` text NOT NULL COMMENT '职位描述',
  `requirement` text COMMENT '职位要求',
  `job_category_id` int(11) NOT NULL COMMENT '职位分类ID',
  `city_code` varchar(20) NOT NULL COMMENT '城市代码',
  `recruitment_channel_id` int(11) DEFAULT NULL COMMENT '招聘渠道ID',
  `salary_min` int(11) DEFAULT NULL COMMENT '最低薪资（月薪，单位：元）',
  `salary_max` int(11) DEFAULT NULL COMMENT '最高薪资（月薪，单位：元）',
  `experience_requirement` varchar(100) DEFAULT NULL COMMENT '经验要求',
  `education_requirement` varchar(100) DEFAULT NULL COMMENT '学历要求',
  `headcount` int(11) DEFAULT 1 COMMENT '招聘人数',
  `status` tinyint(1) DEFAULT 1 COMMENT '状态：1-招聘中，0-已结束',
  `is_hot` tinyint(1) DEFAULT 0 COMMENT '是否热门：1-是，0-否',
  `views` int(11) DEFAULT 0 COMMENT '浏览次数',
  `created_by` int(11) DEFAULT NULL COMMENT '创建人ID',
  `created_at` timestamp DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` timestamp DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`nid`),
  KEY `idx_category` (`job_category_id`),
  KEY `idx_city` (`city_code`),
  KEY `idx_status` (`status`),
  KEY `idx_hot` (`is_hot`),
  KEY `idx_created_at` (`created_at`),
  FOREIGN KEY (`job_category_id`) REFERENCES `job_categories` (`nid`) ON DELETE CASCADE,
  FOREIGN KEY (`city_code`) REFERENCES `cities` (`code`) ON DELETE CASCADE,
  FOREIGN KEY (`recruitment_channel_id`) REFERENCES `recruitment_channels` (`id`) ON DELETE SET NULL,
  FOREIGN KEY (`created_by`) REFERENCES `users` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='职位表';

-- 6. 职位申请表
CREATE TABLE `job_applications` (
  `id` int(11) NOT NULL AUTO_INCREMENT COMMENT '申请ID',
  `job_id` int(11) NOT NULL COMMENT '职位ID',
  `user_id` int(11) NOT NULL COMMENT '申请人ID',
  `resume_url` varchar(255) DEFAULT NULL COMMENT '简历文件URL',
  `cover_letter` text COMMENT '求职信',
  `status` varchar(20) DEFAULT 'pending' COMMENT '申请状态：pending-待处理，reviewing-审核中，accepted-已通过，rejected-已拒绝',
  `review_notes` text COMMENT '审核备注',
  `reviewed_by` int(11) DEFAULT NULL COMMENT '审核人ID',
  `reviewed_at` timestamp NULL DEFAULT NULL COMMENT '审核时间',
  `created_at` timestamp DEFAULT CURRENT_TIMESTAMP COMMENT '申请时间',
  `updated_at` timestamp DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_job_user` (`job_id`, `user_id`),
  KEY `idx_user` (`user_id`),
  KEY `idx_status` (`status`),
  KEY `idx_created_at` (`created_at`),
  FOREIGN KEY (`job_id`) REFERENCES `jobs` (`nid`) ON DELETE CASCADE,
  FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE,
  FOREIGN KEY (`reviewed_by`) REFERENCES `users` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='职位申请表';

-- 7. 产品表
CREATE TABLE `products` (
  `id` int(11) NOT NULL AUTO_INCREMENT COMMENT '产品ID',
  `nid` int(11) NOT NULL COMMENT '产品编号',
  `title` varchar(200) NOT NULL COMMENT '产品标题',
  `description` text COMMENT '产品描述',
  `sub_description` text COMMENT '产品副描述',
  `logo` varchar(255) DEFAULT NULL COMMENT '产品Logo URL',
  `cover` varchar(255) DEFAULT NULL COMMENT '产品封面图 URL',
  `link` varchar(255) DEFAULT NULL COMMENT '产品链接',
  `sort_order` int(11) DEFAULT 0 COMMENT '排序',
  `status` tinyint(1) DEFAULT 1 COMMENT '状态：1-启用，0-禁用',
  `created_at` timestamp DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` timestamp DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_nid` (`nid`),
  KEY `idx_status` (`status`),
  KEY `idx_sort` (`sort_order`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='产品表';

-- 8. 员工故事表
CREATE TABLE `staff_stories` (
  `id` int(11) NOT NULL AUTO_INCREMENT COMMENT '故事ID',
  `name` varchar(100) NOT NULL COMMENT '员工姓名',
  `avatar` varchar(255) DEFAULT NULL COMMENT '头像URL',
  `banner_image` varchar(255) DEFAULT NULL COMMENT '横幅图片URL',
  `remark` text COMMENT '引言/备注',
  `title` varchar(200) NOT NULL COMMENT '故事标题',
  `department` varchar(100) NOT NULL COMMENT '部门',
  `rich_content` longtext COMMENT '富文本内容',
  `sort_order` int(11) DEFAULT 0 COMMENT '排序',
  `status` tinyint(1) DEFAULT 1 COMMENT '状态：1-启用，0-禁用',
  `created_at` timestamp DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` timestamp DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_status` (`status`),
  KEY `idx_sort` (`sort_order`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='员工故事表';

-- 9. 系统配置表
CREATE TABLE `system_configs` (
  `id` int(11) NOT NULL AUTO_INCREMENT COMMENT '配置ID',
  `config_key` varchar(100) NOT NULL COMMENT '配置键',
  `config_value` text COMMENT '配置值',
  `description` varchar(255) DEFAULT NULL COMMENT '配置描述',
  `created_at` timestamp DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` timestamp DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_config_key` (`config_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统配置表';

-- 10. 操作日志表
CREATE TABLE `operation_logs` (
  `id` int(11) NOT NULL AUTO_INCREMENT COMMENT '日志ID',
  `user_id` int(11) DEFAULT NULL COMMENT '操作用户ID',
  `action` varchar(100) NOT NULL COMMENT '操作类型',
  `resource` varchar(100) DEFAULT NULL COMMENT '操作资源',
  `resource_id` varchar(50) DEFAULT NULL COMMENT '资源ID',
  `details` text COMMENT '操作详情',
  `ip_address` varchar(45) DEFAULT NULL COMMENT 'IP地址',
  `user_agent` text COMMENT '用户代理',
  `created_at` timestamp DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
  PRIMARY KEY (`id`),
  KEY `idx_user` (`user_id`),
  KEY `idx_action` (`action`),
  KEY `idx_created_at` (`created_at`),
  FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作日志表';

-- 11. 公司表
create table `company`
(
    companyID int auto_increment primary key,
    name      varchar(50)  not null,
    password  varchar(255) not null,

    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='公司表';

-- 12. 简历表
CREATE TABLE resume (
                        id INT PRIMARY KEY AUTO_INCREMENT,
                        user_id INT NOT NULL,
                        name VARCHAR(100) NOT NULL COMMENT '姓名',
                        gender VARCHAR(10) NOT NULL COMMENT '性别',
                        age INT NOT NULL COMMENT '年龄',
                        phone VARCHAR(20) NOT NULL COMMENT '联系电话',
                        email VARCHAR(100) NOT NULL COMMENT '电子邮箱',
                        job_intention TEXT COMMENT '求职意向',
                        education_experience TEXT COMMENT '教育经历',
                        work_experience TEXT COMMENT '工作经历',
                        skills TEXT COMMENT '技能特长',
                        created_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                        updated_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                        FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
                        UNIQUE KEY unique_user_resume (user_id) COMMENT '每个用户只能有一份简历'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户简历表';

-- 13 验证码表
create table captcha
(
    captchaKey  int         not null
        primary key,
    captchaCode varchar(20) null
);

-- 插入一些测试数据

-- 插入职位分类
INSERT INTO `job_categories` (`name`, `description`, `sort_order`) VALUES
('技术开发', '软件开发、系统架构等技术岗位', 1),
('产品设计', '产品经理、UI/UX设计师等岗位', 2),
('运营市场', '市场推广、运营管理等岗位', 3),
('销售客服', '销售代表、客户服务等岗位', 4);

-- 插入城市数据
INSERT INTO `cities` (`code`, `name`, `province`, `sort_order`) VALUES
('beijing', '北京', '北京市', 1),
('shanghai', '上海', '上海市', 2),
('guangzhou', '广州', '广东省', 3),
('shenzhen', '深圳', '广东省', 4),
('hangzhou', '杭州', '浙江省', 5);

-- 插入招聘渠道
INSERT INTO `recruitment_channels` (`name`, `description`) VALUES
('官网招聘', '公司官网招聘页面'),
('招聘网站', '第三方招聘平台'),
('校园招聘', '高校校园招聘'),
('内部推荐', '员工内部推荐');

-- 插入产品数据
INSERT INTO `products` (`nid`, `title`, `description`, `sub_description`, `sort_order`) VALUES
(1, '拼集招聘', '专业的招聘管理系统', '为企业提供一站式招聘解决方案', 1),
(2, '人才库', '智能人才匹配系统', '基于AI的人才推荐算法', 2),
(3, '面试管理', '在线面试平台', '支持远程面试和面试评估', 3);

-- 插入员工故事
INSERT INTO `staff_stories` (`name`, `title`, `department`, `remark`, `sort_order`) VALUES
('张三', '从实习生到技术专家', '技术部', '在拼集工作的5年，见证了公司的快速发展', 1),
('李四', '产品经理的成长之路', '产品部', '从用户需求到产品落地的完整经历', 2),
('王五', '销售冠军的秘诀', '销售部', '如何成为年度销售冠军的经验分享', 3);

-- 插入验证码
INSERT INTO newpj.captcha (captchaKey,captchaCode) VALUES
                                                       (1,'3VKX'),
                                                       (2,'6KX5'),
                                                       (3,'7UKP'),
                                                       (4,'86X3'),
                                                       (5,'A45D'),
                                                       (7,'EA7T'),
                                                       (8,'SGTD'),
                                                       (9,'TL9T'),
                                                       (10,'YL9C');

DELETE FROM resume WHERE resume.user_id = 1;

ALTER TABLE users
    ADD COLUMN birthday DATE COMMENT '用户生日';

INSERT INTO resume (user_id, name, gender, age, phone, email, job_intention, education_experience, work_experience, skills)
VALUES (
           4, -- 替换为你在上一步获取到的 user_id
           '马子恒',
           '男',
           35, -- 根据生日 1990-05-15 计算出的年龄
           '13912345678',
           'testuser@example.com',
           '后端开发工程师',
           '[{"school":"清华大学","degree":"bachelor","major":"计算机科学","startDate":"2008-09-01","endDate":"2012-07-01"},{"school":"北京大学","degree":"master","major":"软件工程","startDate":"2012-09-01","endDate":"2015-07-01"}]',
           '[{"company":"某科技公司","position":"后端开发","startDate":"2015-08-01","endDate":"2020-03-31","description":"负责后端系统开发与维护。"},{"company":"另一家公司","position":"高级后端工程师","startDate":"2020-04-01","endDate":"2025-07-21","description":"主导新项目架构设计。"}]',
           '["Java", "Spring Boot", "MySQL", "Docker", "Kubernetes", "Redis", "Vue.js"]'
       );

UPDATE users
SET
    phone = '13912345678',       -- 示例手机号码
    email = 'testuser@example.com', -- 示例邮箱地址
    birthday = '2005-08-20'      -- 示例生日日期 (YYYY-MM-DD 格式)
WHERE id = 4;

INSERT INTO resume (
    user_id,
    name,
    gender,
    age,
    phone,
    email,
    job_intention,
    education_experience,
    work_experience,
    skills
) VALUES (
             6,
             'John Doe',
             'Male',
             30,
             '123-456-7890',
             'john.doe@example.com',
             'Seeking a position as a Software Engineer',
             'B.S. in Computer Science, XYZ University, 2015-2019',
             'Software Developer at ABC Corp, 2019-2023',
             'Python, Java, SQL, JavaScript'
         );

ALTER TABLE resume
    MODIFY COLUMN name VARCHAR(100) NULL COMMENT '姓名',
    MODIFY COLUMN gender VARCHAR(10) NULL COMMENT '性别',
    MODIFY COLUMN age INT NULL COMMENT '年龄',
    MODIFY COLUMN phone VARCHAR(20) NULL COMMENT '联系电话',
    MODIFY COLUMN email VARCHAR(100) NULL COMMENT '电子邮箱';