-- ============================================
-- 博客系统数据库完整初始化脚本
-- MySQL 8+
-- ============================================

-- 1. 创建数据库
CREATE DATABASE IF NOT EXISTS blog_system
  DEFAULT CHARACTER SET utf8mb4
  COLLATE utf8mb4_general_ci;

USE blog_system;

-- ============================================
-- 2. 基础表结构
-- ============================================

-- 用户表
CREATE TABLE IF NOT EXISTS user (
    id              BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID',
    username        VARCHAR(64)  NOT NULL UNIQUE COMMENT '用户名',
    password        VARCHAR(255) NOT NULL COMMENT '密码（BCrypt）',
    email           VARCHAR(128) NULL UNIQUE COMMENT '邮箱',
    nickname        VARCHAR(64)  NOT NULL COMMENT '昵称',
    avatar_url      VARCHAR(512) NULL COMMENT '头像URL',
    role            VARCHAR(32)  NOT NULL DEFAULT 'USER' COMMENT '角色：USER/ADMIN',
    status          TINYINT      NOT NULL DEFAULT 1 COMMENT '状态：0禁用 1正常',
    created_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_username (username),
    INDEX idx_email (email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 标签表
CREATE TABLE IF NOT EXISTS tag (
    id              BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT COMMENT '标签ID',
    name            VARCHAR(64)  NOT NULL UNIQUE COMMENT '标签名称',
    color           VARCHAR(16)  NULL COMMENT '标签颜色',
    article_count   INT          NOT NULL DEFAULT 0 COMMENT '文章数量',
    created_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='标签表';

-- 文件表（OSS文件元数据）
CREATE TABLE IF NOT EXISTS file_object (
    id              BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT,
    user_id         BIGINT UNSIGNED NULL COMMENT '上传用户ID',
    oss_bucket      VARCHAR(128) NOT NULL COMMENT 'OSS Bucket',
    oss_key         VARCHAR(512) NOT NULL COMMENT 'OSS Key',
    url             VARCHAR(512) NOT NULL COMMENT '访问URL',
    file_name       VARCHAR(255) NOT NULL COMMENT '文件名',
    file_type       VARCHAR(64)  NULL COMMENT '文件类型',
    file_size       BIGINT UNSIGNED NULL COMMENT '文件大小（字节）',
    created_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_user (user_id),
    CONSTRAINT fk_file_user FOREIGN KEY (user_id) REFERENCES user(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文件对象表';

-- 个人简介表
CREATE TABLE IF NOT EXISTS profile (
    id              BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT,
    user_id         BIGINT UNSIGNED NOT NULL UNIQUE COMMENT '用户ID',
    introduction    TEXT         NULL COMMENT '个人简介',
    avatar_url      VARCHAR(512) NULL COMMENT '头像URL',
    github_url      VARCHAR(512) NULL COMMENT 'GitHub链接',
    email           VARCHAR(128) NULL COMMENT '邮箱',
    location        VARCHAR(128) NULL COMMENT '位置',
    about_content   LONGTEXT     NULL COMMENT '关于我Markdown内容',
    created_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_profile_user FOREIGN KEY (user_id) REFERENCES user(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='个人简介表';

-- ============================================
-- 3. 文章相关表
-- ============================================

-- 文章分类表
CREATE TABLE IF NOT EXISTS article_category (
    id              BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT,
    name            VARCHAR(64) NOT NULL COMMENT '分类名称',
    code            VARCHAR(64) NOT NULL UNIQUE COMMENT '分类代码',
    sort_order      INT NOT NULL DEFAULT 0 COMMENT '排序顺序',
    created_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文章分类表';

-- 文章表
CREATE TABLE IF NOT EXISTS article (
    id              BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT COMMENT '文章ID',
    title           VARCHAR(255) NOT NULL COMMENT '标题',
    summary         TEXT         NULL COMMENT '摘要',
    content         TEXT         NULL COMMENT 'Markdown内容',
    html_content    LONGTEXT     NULL COMMENT '渲染后的HTML内容',
    cover_url       VARCHAR(512) NULL COMMENT '封面图URL',
    markdown_url    VARCHAR(512) NULL COMMENT 'Markdown文件OSS URL',
    author_id       BIGINT UNSIGNED NOT NULL COMMENT '作者ID',
    category        VARCHAR(64)  NOT NULL DEFAULT 'BLOG' COMMENT '分类：BLOG/PROJECT/DOC',
    status          TINYINT      NOT NULL DEFAULT 0 COMMENT '状态：0草稿 1已发布 2已删除',
    view_count      INT          NOT NULL DEFAULT 0 COMMENT '浏览量',
    like_count      INT          NOT NULL DEFAULT 0 COMMENT '点赞数',
    is_top          TINYINT      NOT NULL DEFAULT 0 COMMENT '是否置顶',
    published_at    DATETIME     NULL COMMENT '发布时间',
    created_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_author (author_id),
    INDEX idx_category (category),
    INDEX idx_status (status),
    INDEX idx_published (published_at),
    CONSTRAINT fk_article_author FOREIGN KEY (author_id) REFERENCES user(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文章表';

-- 文章标签关联表
CREATE TABLE IF NOT EXISTS article_tag (
    id              BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT,
    article_id      BIGINT UNSIGNED NOT NULL COMMENT '文章ID',
    tag_id          BIGINT UNSIGNED NOT NULL COMMENT '标签ID',
    created_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_article_tag (article_id, tag_id),
    INDEX idx_tag (tag_id),
    CONSTRAINT fk_at_article FOREIGN KEY (article_id) REFERENCES article(id) ON DELETE CASCADE,
    CONSTRAINT fk_at_tag FOREIGN KEY (tag_id) REFERENCES tag(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文章标签关联表';


-- ============================================
-- 4. 文档相关表
-- ============================================

-- 文档分类表
CREATE TABLE IF NOT EXISTS doc_category (
    id              BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT COMMENT '分类ID',
    name            VARCHAR(64)  NOT NULL COMMENT '分类名称',
    code            VARCHAR(64)  NOT NULL UNIQUE COMMENT '分类代码（如：0x00_读论文）',
    description     TEXT         NULL COMMENT '分类描述',
    sort_order      INT          NOT NULL DEFAULT 0 COMMENT '排序顺序',
    parent_id       BIGINT UNSIGNED NULL COMMENT '父分类ID（支持多级分类）',
    doc_count       INT          NOT NULL DEFAULT 0 COMMENT '文档数量',
    created_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_code (code),
    INDEX idx_parent (parent_id),
    INDEX idx_sort (sort_order),
    CONSTRAINT fk_doc_category_parent FOREIGN KEY (parent_id) REFERENCES doc_category(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文档分类表';

-- 文档表
CREATE TABLE IF NOT EXISTS document (
    id              BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT COMMENT '文档ID',
    title           VARCHAR(255) NOT NULL COMMENT '文档标题',
    content         LONGTEXT     NULL COMMENT 'Markdown内容',
    html_content    LONGTEXT     NULL COMMENT '渲染后的HTML内容',
    summary         TEXT         NULL COMMENT '文档摘要',
    category_id     BIGINT UNSIGNED NULL COMMENT '分类ID',
    author_id       BIGINT UNSIGNED NOT NULL COMMENT '作者ID',
    markdown_url    VARCHAR(512) NULL COMMENT 'Markdown文件OSS URL',
    status          TINYINT      NOT NULL DEFAULT 1 COMMENT '状态：0草稿 1已发布 2已删除',
    view_count      INT          NOT NULL DEFAULT 0 COMMENT '浏览量',
    sort_order      INT          NOT NULL DEFAULT 0 COMMENT '排序顺序',
    published_at    DATETIME     NULL COMMENT '发布时间',
    created_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_category (category_id),
    INDEX idx_author (author_id),
    INDEX idx_status (status),
    INDEX idx_sort (sort_order),
    CONSTRAINT fk_document_category FOREIGN KEY (category_id) REFERENCES doc_category(id) ON DELETE RESTRICT,
    CONSTRAINT fk_document_author FOREIGN KEY (author_id) REFERENCES user(id) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文档表';

-- ============================================
-- 5. 导航相关表
-- ============================================

-- 导航分类表
CREATE TABLE IF NOT EXISTS navigation_category (
    id              BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT COMMENT '分类ID',
    name            VARCHAR(64)  NOT NULL COMMENT '分类名称',
    code            VARCHAR(64)  NULL COMMENT '分类代码',
    description     VARCHAR(255) NULL COMMENT '分类描述',
    sort_order      INT          NOT NULL DEFAULT 0 COMMENT '排序顺序',
    status          TINYINT      NOT NULL DEFAULT 1 COMMENT '状态：0禁用 1启用',
    created_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_status (status),
    INDEX idx_sort (sort_order)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='导航分类表';

-- 站点导航表
CREATE TABLE IF NOT EXISTS navigation (
    id              BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT COMMENT '导航ID',
    name            VARCHAR(64)  NOT NULL COMMENT '导航名称',
    url             VARCHAR(512) NOT NULL COMMENT '链接地址',
    description     VARCHAR(255) NULL COMMENT '描述',
    category_id     BIGINT UNSIGNED NULL COMMENT '分类ID',
    sort_order      INT          NOT NULL DEFAULT 0 COMMENT '排序顺序',
    is_external     TINYINT      NOT NULL DEFAULT 0 COMMENT '是否外部链接：0内部 1外部',
    status          TINYINT      NOT NULL DEFAULT 1 COMMENT '状态：0禁用 1启用',
    created_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_status (status),
    INDEX idx_sort (sort_order),
    INDEX idx_category_id (category_id),
    CONSTRAINT fk_navigation_category FOREIGN KEY (category_id) REFERENCES navigation_category(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='站点导航表';

-- ============================================
-- 6. 项目相关表
-- ============================================

-- 项目表
CREATE TABLE IF NOT EXISTS project (
    id              BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT COMMENT '项目ID',
    title           VARCHAR(255) NOT NULL COMMENT '标题',
    summary         TEXT         NULL COMMENT '摘要',
    content         TEXT         NULL COMMENT 'Markdown内容',
    html_content    LONGTEXT     NULL COMMENT '渲染后的HTML内容',
    cover_url       VARCHAR(512) NULL COMMENT '封面图URL',
    markdown_url    VARCHAR(512) NULL COMMENT 'Markdown文件OSS URL',
    author_id       BIGINT UNSIGNED NOT NULL COMMENT '作者ID',
    category        VARCHAR(64)  NULL COMMENT '分类',
    status          TINYINT      NOT NULL DEFAULT 0 COMMENT '状态：0草稿 1已发布 2已删除',
    view_count      INT          NOT NULL DEFAULT 0 COMMENT '浏览量',
    like_count      INT          NOT NULL DEFAULT 0 COMMENT '点赞数',
    is_top          TINYINT      NOT NULL DEFAULT 0 COMMENT '是否置顶',
    published_at    DATETIME     NULL COMMENT '发布时间',
    created_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_author (author_id),
    INDEX idx_category (category),
    INDEX idx_status (status),
    INDEX idx_published (published_at),
    CONSTRAINT fk_project_author FOREIGN KEY (author_id) REFERENCES user(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='项目表';

-- 项目分类表
CREATE TABLE IF NOT EXISTS project_category (
    id              BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT,
    name            VARCHAR(64) NOT NULL COMMENT '分类名称',
    code            VARCHAR(64) NOT NULL UNIQUE COMMENT '分类代码',
    sort_order      INT NOT NULL DEFAULT 0 COMMENT '排序顺序',
    created_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='项目分类表';

-- 项目标签表
CREATE TABLE IF NOT EXISTS project_tag (
    id              BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT,
    name            VARCHAR(64) NOT NULL UNIQUE COMMENT '标签名',
    color           VARCHAR(16) DEFAULT '#409EFF' COMMENT '颜色',
    sort_order      INT NOT NULL DEFAULT 0 COMMENT '排序',
    created_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='项目标签表';

-- 项目-标签关联表
CREATE TABLE IF NOT EXISTS project_tag_link (
    id              BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT,
    project_id      BIGINT UNSIGNED NOT NULL COMMENT '项目ID',
    tag_id          BIGINT UNSIGNED NOT NULL COMMENT '标签ID',
    created_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_ptl (project_id, tag_id),
    INDEX idx_tag (tag_id),
    CONSTRAINT fk_ptl_project FOREIGN KEY (project_id) REFERENCES project(id) ON DELETE CASCADE,
    CONSTRAINT fk_ptl_tag FOREIGN KEY (tag_id) REFERENCES project_tag(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='项目标签关联表';

-- 文档标签表
CREATE TABLE IF NOT EXISTS document_tag (
    id              BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT,
    name            VARCHAR(64) NOT NULL UNIQUE COMMENT '标签名',
    color           VARCHAR(16) DEFAULT '#409EFF' COMMENT '颜色',
    sort_order      INT NOT NULL DEFAULT 0 COMMENT '排序',
    created_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文档标签表';

-- 文档-标签关联表
CREATE TABLE IF NOT EXISTS document_tag_link (
    id              BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT,
    document_id     BIGINT UNSIGNED NOT NULL COMMENT '文档ID',
    tag_id          BIGINT UNSIGNED NOT NULL COMMENT '标签ID',
    created_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_dtl (document_id, tag_id),
    INDEX idx_tag (tag_id),
    CONSTRAINT fk_dtl_doc FOREIGN KEY (document_id) REFERENCES document(id) ON DELETE CASCADE,
    CONSTRAINT fk_dtl_tag FOREIGN KEY (tag_id) REFERENCES document_tag(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文档标签关联表';

-- 导航标签表
CREATE TABLE IF NOT EXISTS navigation_tag (
    id              BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT,
    name            VARCHAR(64) NOT NULL UNIQUE COMMENT '标签名',
    color           VARCHAR(16) DEFAULT '#409EFF' COMMENT '颜色',
    sort_order      INT NOT NULL DEFAULT 0 COMMENT '排序',
    created_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='导航标签表';

-- 导航-标签关联表
CREATE TABLE IF NOT EXISTS navigation_tag_link (
    id              BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT,
    navigation_id   BIGINT UNSIGNED NOT NULL COMMENT '导航ID',
    tag_id          BIGINT UNSIGNED NOT NULL COMMENT '标签ID',
    created_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_ntl (navigation_id, tag_id),
    INDEX idx_tag (tag_id),
    CONSTRAINT fk_ntl_nav FOREIGN KEY (navigation_id) REFERENCES navigation(id) ON DELETE CASCADE,
    CONSTRAINT fk_ntl_tag FOREIGN KEY (tag_id) REFERENCES navigation_tag(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='导航标签关联表';

-- ============================================
-- 7. 首页推荐
-- ============================================

CREATE TABLE IF NOT EXISTS featured (
    id              BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT,
    item_id         BIGINT UNSIGNED NOT NULL COMMENT '文章/项目/文档/导航ID',
    item_type       VARCHAR(32) NOT NULL COMMENT 'article/project/document/navigation',
    sort_order      INT NOT NULL DEFAULT 0,
    created_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_featured (item_id, item_type),
    INDEX idx_type (item_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='首页推荐内容表';

-- ============================================
-- 8. 访问日志
-- ============================================

-- 访问日志表
CREATE TABLE IF NOT EXISTS access_log (
    id              BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT,
    ip              VARCHAR(45)  NULL COMMENT '访问者IP',
    uri             VARCHAR(512) NOT NULL COMMENT '请求URI',
    method          VARCHAR(10)  NOT NULL DEFAULT 'GET' COMMENT '请求方法',
    user_agent      VARCHAR(512) NULL COMMENT 'User-Agent',
    referer         VARCHAR(512) NULL COMMENT 'Referer',
    response_time   INT          NULL COMMENT '响应时间(ms)',
    user_id         BIGINT UNSIGNED NULL COMMENT '用户ID（已登录用户）',
    created_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '访问时间',
    INDEX idx_created_at (created_at),
    INDEX idx_uri (uri),
    INDEX idx_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='访问日志表';

-- ============================================
-- ============================================
-- 9. 初始数据
-- ============================================

-- 初始化管理员用户（密码：admin123，username 字段存邮箱）
INSERT INTO user (username, password, nickname, role, status)
VALUES ('blog@mail.com', '$2b$10$OoUYvuH3Ys8Nq1qfOZODx.8ea6K3Bf.Ya1/9nAa1p5Ph6MSV/NDM.', '管理员', 'ADMIN', 1)
ON DUPLICATE KEY UPDATE nickname = VALUES(nickname);

-- ============================================
-- 初始化完成 (MySQL + Redis + MinIO + Elasticsearch + RabbitMQ)
-- ============================================

