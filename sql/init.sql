-- ====================================================
-- 社交旅游推荐系统 - 数据库初始化脚本
-- ====================================================

-- 创建数据库
CREATE DATABASE IF NOT EXISTS travel_social DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE travel_social;

-- ====================================================
-- 1. 用户表 (users)
-- ====================================================
CREATE TABLE IF NOT EXISTS users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID',
    username VARCHAR(50) UNIQUE NOT NULL COMMENT '用户名',
    password VARCHAR(100) NOT NULL COMMENT '密码（加密存储）',
    email VARCHAR(100) UNIQUE COMMENT '邮箱',
    phone VARCHAR(20) UNIQUE COMMENT '手机号',
    nickname VARCHAR(50) COMMENT '昵称',
    avatar VARCHAR(255) COMMENT '头像URL',
    gender TINYINT DEFAULT 0 COMMENT '性别：0-未知，1-男，2-女',
    signature VARCHAR(200) COMMENT '个性签名',
    role TINYINT DEFAULT 0 COMMENT '角色：0-普通用户，1-管理员',
    status TINYINT DEFAULT 1 COMMENT '状态：0-禁用，1-正常',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间',
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
    INDEX idx_username (username),
    INDEX idx_email (email),
    INDEX idx_phone (phone)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

-- ====================================================
-- 2. 城市表 (cities)
-- ====================================================
CREATE TABLE IF NOT EXISTS cities (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '城市ID',
    city_name VARCHAR(50) NOT NULL COMMENT '城市名称',
    province VARCHAR(50) COMMENT '省份',
    description TEXT COMMENT '城市描述',
    cover_image VARCHAR(255) COMMENT '城市封面图',
    hot_score INT DEFAULT 0 COMMENT '热度分数',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
    INDEX idx_city_name (city_name),
    INDEX idx_hot_score (hot_score)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='城市表';

-- ====================================================
-- 3. 景点表 (attractions)
-- ====================================================
CREATE TABLE IF NOT EXISTS attractions (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '景点ID',
    city_id BIGINT NOT NULL COMMENT '所属城市ID',
    name VARCHAR(100) NOT NULL COMMENT '景点名称',
    description TEXT COMMENT '景点描述',
    images JSON COMMENT '景点图片列表（JSON数组）',
    tags JSON COMMENT '景点标签（JSON数组）',
    rating DECIMAL(3,2) DEFAULT 0.00 COMMENT '评分（0-5分）',
    address VARCHAR(200) COMMENT '详细地址',
    opening_hours VARCHAR(100) COMMENT '开放时间',
    ticket_price VARCHAR(50) COMMENT '门票价格',
    view_count INT DEFAULT 0 COMMENT '浏览次数',
    collect_count INT DEFAULT 0 COMMENT '收藏次数',
    comment_count INT DEFAULT 0 COMMENT '评论次数',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
    FOREIGN KEY (city_id) REFERENCES cities(id),
    INDEX idx_city_id (city_id),
    INDEX idx_name (name),
    INDEX idx_rating (rating),
    INDEX idx_collect_count (collect_count)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='景点表';

-- ====================================================
-- 4. 用户偏好表 (user_preferences)
-- ====================================================
CREATE TABLE IF NOT EXISTS user_preferences (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '偏好ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    preference_type VARCHAR(20) NOT NULL COMMENT '偏好类型',
    preference_value VARCHAR(50) NOT NULL COMMENT '偏好值',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_user_id (user_id),
    UNIQUE KEY uk_user_preference (user_id, preference_type, preference_value)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户偏好表';

-- ====================================================
-- 5. 评论表 (comments)
-- ====================================================
CREATE TABLE IF NOT EXISTS comments (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '评论ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    attraction_id BIGINT NOT NULL COMMENT '景点ID',
    content TEXT NOT NULL COMMENT '评论内容',
    parent_id BIGINT DEFAULT 0 COMMENT '父评论ID（0表示一级评论）',
    likes INT DEFAULT 0 COMMENT '点赞数',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '评论时间',
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (attraction_id) REFERENCES attractions(id) ON DELETE CASCADE,
    INDEX idx_attraction_id (attraction_id),
    INDEX idx_user_id (user_id),
    INDEX idx_parent_id (parent_id),
    INDEX idx_created_time (created_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='评论表';

-- ====================================================
-- 6. 收藏表 (favorites)
-- ====================================================
CREATE TABLE IF NOT EXISTS favorites (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '收藏ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    attraction_id BIGINT NOT NULL COMMENT '景点ID',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '收藏时间',
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (attraction_id) REFERENCES attractions(id) ON DELETE CASCADE,
    UNIQUE KEY uk_user_attraction (user_id, attraction_id),
    INDEX idx_user_id (user_id),
    INDEX idx_attraction_id (attraction_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='收藏表';

-- ====================================================
-- 7. 足迹表 (footprints)
-- ====================================================
CREATE TABLE IF NOT EXISTS footprints (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '足迹ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    attraction_id BIGINT NOT NULL COMMENT '景点ID',
    visit_date DATE COMMENT '访问日期',
    notes TEXT COMMENT '足迹备注',
    is_public TINYINT DEFAULT 1 COMMENT '是否公开：0-私密，1-公开',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (attraction_id) REFERENCES attractions(id) ON DELETE CASCADE,
    INDEX idx_user_id (user_id),
    INDEX idx_attraction_id (attraction_id),
    INDEX idx_visit_date (visit_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='足迹表';

-- ====================================================
-- 8. 评论点赞表 (comment_likes)
-- ====================================================
CREATE TABLE IF NOT EXISTS comment_likes (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '点赞ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    comment_id BIGINT NOT NULL COMMENT '评论ID',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '点赞时间',
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (comment_id) REFERENCES comments(id) ON DELETE CASCADE,
    UNIQUE KEY uk_user_comment (user_id, comment_id),
    INDEX idx_comment_id (comment_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='评论点赞表';

-- ====================================================
-- 9. 私信表 (messages) - 可选
-- ====================================================
CREATE TABLE IF NOT EXISTS messages (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '消息ID',
    sender_id BIGINT NOT NULL COMMENT '发送者ID',
    receiver_id BIGINT NOT NULL COMMENT '接收者ID',
    content TEXT NOT NULL COMMENT '消息内容',
    is_read TINYINT DEFAULT 0 COMMENT '是否已读：0-未读，1-已读',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '发送时间',
    FOREIGN KEY (sender_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (receiver_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_sender_id (sender_id),
    INDEX idx_receiver_id (receiver_id),
    INDEX idx_created_time (created_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='私信表';

-- ====================================================
-- 初始化测试数据
-- ====================================================

-- 插入测试用户（密码为 123456 的 BCrypt 加密）
-- admin 用户 role=1（管理员），test_user role=0（普通用户）
INSERT INTO users (username, password, email, phone, nickname, gender, role) VALUES
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', 'admin@travel.com', '13800138000', '管理员', 1, 1),
('test_user', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', 'test@travel.com', '13900139000', '测试用户', 2, 0);

-- 插入热门城市
INSERT INTO cities (city_name, province, description, hot_score) VALUES
('北京', '北京市', '中国首都，历史文化名城', 100),
('上海', '上海市', '国际大都市，现代化经济中心', 95),
('杭州', '浙江省', '人间天堂，风景秀丽', 90),
('成都', '四川省', '美食之都，休闲之城', 88),
('西安', '陕西省', '千年古都，丝绸之路起点', 85);

COMMIT;

-- ====================================================
-- 轮播图表 (banners)
-- ====================================================
CREATE TABLE IF NOT EXISTS banners (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '轮播图ID',
    title VARCHAR(100) NOT NULL COMMENT '标题',
    image_url VARCHAR(500) NOT NULL COMMENT '图片URL',
    link_url VARCHAR(500) COMMENT '点击跳转链接',
    attraction_id BIGINT COMMENT '关联景点ID（可为空）',
    sort_order INT DEFAULT 0 COMMENT '排序权重（值越大越靠前）',
    status TINYINT DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
    INDEX idx_status (status),
    INDEX idx_sort_order (sort_order)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='首页轮播图表';

-- ====================================================
-- 数据库升级脚本（已建库时手动执行）
-- ====================================================
-- 如果 users 表已存在但缺少 role 字段，执行以下语句：
-- ALTER TABLE users ADD COLUMN role TINYINT DEFAULT 0 COMMENT '角色：0-普通用户，1-管理员' AFTER signature;
-- UPDATE users SET role = 1 WHERE username = 'admin';

-- 如果数据库已存在，单独执行轮播图建表语句：
-- CREATE TABLE IF NOT EXISTS banners ( ... )  见上方建表语句
