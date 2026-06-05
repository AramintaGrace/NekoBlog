<p align="center">
  <img src="https://img.shields.io/badge/Spring%20Boot-3.1.5-brightgreen?logo=springboot" alt="Spring Boot">
  <img src="https://img.shields.io/badge/Vue-3.4-4FC08D?logo=vuedotjs" alt="Vue">
  <img src="https://img.shields.io/badge/Java-17-orange?logo=openjdk" alt="Java 17">
  <img src="https://img.shields.io/badge/MySQL-8.0-4479A1?logo=mysql" alt="MySQL">
  <img src="https://img.shields.io/badge/Redis-7-DC382D?logo=redis" alt="Redis">
  <img src="https://img.shields.io/badge/Elasticsearch-8.11-005571?logo=elasticsearch" alt="Elasticsearch">
  <img src="https://img.shields.io/badge/Docker-Ready-2496ED?logo=docker" alt="Docker">
  <img src="https://img.shields.io/badge/License-GPLv3-blue" alt="License">
</p>

<h1 align="center">🐱 NekoBlog</h1>
<p align="center"><strong>一个功能完备的现代化个人博客系统</strong></p>

---

## 📖 目录

- [项目简介](#项目简介)
- [功能特性](#功能特性)
- [技术架构](#技术架构)
- [项目结构](#项目结构)
- [快速开始](#快速开始)
- [配置说明](#配置说明)
- [API 文档](#api-文档)
- [部署指南](#部署指南)
- [许可证](#许可证)

---

## 项目简介

NekoBlog 是一个基于 **Spring Boot 3 + Vue 3** 的全栈个人博客系统。它不仅是博客，更是一个集文章发布、项目展示、文档管理、导航收藏于一体的个人知识管理平台。

### 核心模块

| 模块 | 说明 |
|------|------|
| **📝 博客文章** | Markdown 写作，分类/标签管理，全文搜索，点赞互动 |
| **🚀 项目展示** | 作品集展示，分类/标签，封面图 |
| **📚 文档系统** | 多级分类，Markdown 文档，知识库管理 |
| **🔗 导航收藏** | 站内外链接收藏，分类/标签管理 |
| **⭐ 首页推荐** | 灵活的首页内容精选 |
| **📊 管理后台** | 数据仪表盘、Docker 容器状态监控 |
| **🔍 全文搜索** | Elasticsearch 驱动的跨模块搜索 |

---

## 功能特性

### 面向访客

- 🏠 **首页** — 精选推荐、热门文章、个人介绍
- 📝 **文章浏览** — 分页列表、分类筛选、关键词搜索、全文搜索、点赞
- 🚀 **项目展示** — 作品集浏览、分类/标签过滤
- 📚 **文档阅读** — 多级分类文档树、Markdown 渲染
- 🔗 **导航页面** — 分类导航链接、外部跳转
- 👤 **关于页面** — 博主个人信息、GitHub、位置等

### 面向管理员

- 📊 **仪表盘** — 文章/文档/项目数量统计、浏览量分析、Docker 容器状态
- ✍️ **文章管理** — 创建/编辑/删除、Markdown 编辑器（Vditor）、草稿/发布、置顶、批量操作、ES 索引重建
- 🚀 **项目管理** — 创建/编辑/删除项目、分类/标签
- 📚 **文档管理** — 创建/编辑/删除文档、多级分类
- 🔗 **导航管理** — 创建/编辑/删除导航链接、分类
- ⭐ **推荐管理** — 首页精选内容挑选与排序
- 🏷️ **标签管理** — 统一标签的增删改及颜色设置
- 📁 **文件管理** — MinIO 对象存储，文件上传/预览/删除
- 👤 **个人设置** — 修改头像、昵称、邮箱、密码、个人简介、关于页面内容
- 📈 **系统全览** — 数据库表统计、Docker 容器健康状态

---

## 技术架构

### 技术栈

```
┌─────────────────────────────────────────────────────────┐
│                       Frontend                          │
│  Vue 3 · Vite · Element Plus · TailwindCSS             │
│  Pinia · Vue Router · ECharts · Vditor · Axios         │
│  Markdown-it · highlight.js                             │
├─────────────────────────────────────────────────────────┤
│                       Backend                           │
│  Spring Boot 3.1.5 · Java 17 · Maven                   │
│  Spring Security · JWT (jjwt 0.12.3)                   │
│  MyBatis-Plus 3.5.5 · Spring Data Elasticsearch        │
│  Spring AMQP (RabbitMQ) · Spring Data Redis            │
│  MinIO Client 8.5.7 · flexmark 0.64.8                  │
│  SpringDoc OpenAPI 2.3.0                                │
├─────────────────────────────────────────────────────────┤
│                     Middleware                          │
│  MySQL 8.0 · Redis 7 · Elasticsearch 8.11              │
│  RabbitMQ 3.12 · MinIO                                 │
├─────────────────────────────────────────────────────────┤
│                    Deployment                           │
│  Docker · Docker Compose · Nginx                       │
└─────────────────────────────────────────────────────────┘
```

### 架构亮点

- **前后端分离** — Vue 3 SPA + Spring Boot REST API，独立部署
- **JWT 无状态认证** — 基于 Token 的认证方案，支持角色鉴权（USER/ADMIN）
- **Elasticsearch 全文搜索** — 文章/文档/项目内容索引，支持高亮搜索
- **RabbitMQ 异步处理** — 访问日志异步写入 + ES 数据同步消息队列
- **MinIO 对象存储** — 图片、文件、Markdown 文档的云端存储
- **MyBatis-Plus 分页** — 统一的分页查询封装
- **Docker 全容器化** — 所有服务通过 Docker Compose 一键编排

---

## 项目结构

```
NekoBlog/
├── src/main/java/com/neko/blog/   # 后端源码
│   ├── BlogApplication.java       # Spring Boot 启动类
│   ├── common/                     # 通用工具类
│   │   └── Result.java            # 统一响应封装
│   ├── config/                     # 配置类
│   │   ├── SecurityConfig.java    # Spring Security 配置
│   │   ├── JwtConfig.java         # JWT 配置
│   │   ├── ElasticsearchConfig.java
│   │   ├── RabbitMQConfig.java    # 消息队列配置
│   │   ├── OssConfig.java         # MinIO 配置
│   │   ├── MyBatisPlusConfig.java # 分页插件配置
│   │   └── WebMvcConfig.java      # CORS/静态资源配置
│   ├── controller/                 # 控制器层（18 个 Controller）
│   │   ├── ArticleController.java # 文章接口
│   │   ├── AuthController.java    # 认证接口（注册/登录/改密）
│   │   ├── ProjectController.java # 项目接口
│   │   ├── DocumentController.java# 文档接口
│   │   ├── NavigationController.java # 导航接口
│   │   ├── FileController.java    # 文件上传接口
│   │   ├── ProfileController.java # 个人信息接口
│   │   ├── FeaturedController.java# 推荐管理接口
│   │   ├── StatisticsController.java # 统计接口
│   │   └── ...                    # 分类/标签等管理接口
│   ├── service/                    # 业务逻辑层
│   │   ├── ArticleService.java
│   │   ├── ArticleSearchService.java # ES 搜索服务
│   │   ├── MarkdownService.java   # Markdown 渲染服务
│   │   ├── OssService.java        # 对象存储服务
│   │   ├── StatisticsService.java # 统计服务
│   │   ├── DockerService.java     # Docker 容器检测服务
│   │   └── impl/                  # 实现类
│   ├── mapper/                     # MyBatis-Plus Mapper（22 个）
│   ├── entity/                     # 数据库实体（22 个表）
│   ├── document/                   # Elasticsearch Document
│   │   ├── ArticleDocument.java
│   │   ├── DocumentDocument.java
│   │   └── ProjectDocument.java
│   ├── repository/                 # ES Repository
│   ├── mq/                         # RabbitMQ 消费者
│   │   ├── AccessLogConsumer.java # 访问日志异步写入
│   │   ├── ArticleSyncConsumer.java
│   │   ├── DocumentSyncConsumer.java
│   │   └── ProjectSyncConsumer.java
│   ├── filter/                     # JWT 认证过滤器
│   ├── dto/                        # 数据传输对象
│   │   └── SearchResult.java
│   ├── exception/                  # 全局异常处理
│   └── util/                       # 工具类
│       ├── JwtUtil.java
│       ├── FileUploadValidator.java
│       └── PasswordGenerator.java
├── frontend/                       # 前端源码
│   ├── src/
│   │   ├── main.js                # 入口文件
│   │   ├── App.vue                # 根组件
│   │   ├── router/index.js        # 路由配置
│   │   ├── stores/                # Pinia 状态管理
│   │   │   ├── user.js            # 用户登录状态
│   │   │   └── theme.js           # 主题切换
│   │   ├── utils/api.js           # Axios 封装 + 拦截器
│   │   ├── layouts/               # 布局组件
│   │   │   ├── MainLayout.vue     # 前台布局
│   │   │   └── AdminLayout.vue    # 后台布局
│   │   ├── views/                 # 页面组件
│   │   │   ├── Home.vue          # 首页
│   │   │   ├── Articles.vue      # 文章列表
│   │   │   ├── ArticleDetail.vue # 文章详情
│   │   │   ├── Projects.vue      # 项目列表
│   │   │   ├── ProjectDetail.vue # 项目详情
│   │   │   ├── Docs.vue          # 文档列表
│   │   │   ├── DocDetail.vue     # 文档详情
│   │   │   ├── Navigation.vue    # 导航页面
│   │   │   ├── About.vue         # 关于页面
│   │   │   ├── Login.vue         # 登录页
│   │   │   ├── Profile.vue       # 个人中心
│   │   │   └── admin/            # 后台管理页面
│   │   │       ├── Dashboard.vue # 仪表盘
│   │   │       ├── Articles.vue  # 文章管理
│   │   │       ├── ArticleEdit.vue # 文章编辑器
│   │   │       ├── Projects.vue  # 项目管理
│   │   │       ├── ProjectEdit.vue # 项目编辑器
│   │   │       ├── Documents.vue # 文档管理
│   │   │       ├── DocumentEdit.vue # 文档编辑器
│   │   │       ├── Navigations.vue # 导航管理
│   │   │       ├── FileManager.vue # 文件管理
│   │   │       ├── Settings.vue  # 系统设置
│   │   │       └── ...           # 分类/标签管理页面
│   │   └── components/           # 公共组件
│   ├── package.json
│   ├── vite.config.js
│   ├── tailwind.config.js
│   ├── Dockerfile                 # 前端 Docker 镜像
│   └── nginx/default.conf         # Nginx 配置
├── sql/blog.sql                   # 数据库初始化脚本（15 张表 + 初始数据）
├── docker-compose.yml             # Docker Compose 编排（6 个服务）
├── Dockerfile                     # 后端 Docker 镜像
└── pom.xml                        # Maven 配置
```

---

## 快速开始

### 前置要求

| 方式 | 需要安装 |
|------|---------|
| **Docker 部署（推荐）** | Docker + Docker Compose |
| **本地开发** | JDK 17 + Maven 3.8+ + Node.js 18+ + MySQL 8.0 + Redis 7 + Elasticsearch 8.11 + RabbitMQ 3.12 + MinIO |

### 方式一：Docker Compose 一键部署（推荐）

```bash
# 1. 克隆项目
git clone https://github.com/AramintaGrace/NekoBlog.git
cd NekoBlog

# 2. 启动所有服务（MySQL, Redis, MinIO, Elasticsearch, RabbitMQ）
docker compose up -d

# 3. 构建并启动应用
# 后端
docker build -t blog-backend .
docker run -d --name blog-backend --network blog_blog_network -p 8080:8080 blog-backend

# 前端
cd frontend
docker build -t blog-frontend .
docker run -d --name blog-frontend --network blog_blog_network -p 80:80 blog-frontend
```

启动后访问：
- 🌐 **博客前台** — `http://localhost`
- ⚙️ **管理后台** — `http://localhost/admin`
- 📖 **API 文档** — `http://localhost:8080/swagger-ui/index.html`
- 📦 **MinIO 控制台** — `http://localhost:9001`（minioadmin / minioadmin123）
- 🐰 **RabbitMQ 管理** — `http://localhost:15672`（blog_user / blog_rabbit_password）

> 默认管理员账号：`blog@mail.com` / `admin123`

### 方式二：本地开发

```bash
# 1. 启动中间件
docker compose up -d mysql redis minio elasticsearch rabbitmq

# 2. 启动后端
mvn spring-boot:run -Dspring-boot.run.profiles=dev

# 3. 启动前端
cd frontend
npm install
npm run dev
```

前端开发服务器运行在 `http://localhost:5173`，会自动代理 API 请求到后端 `http://localhost:8080`。

---

## 配置说明

### 后端配置

主配置文件位于 `src/main/resources/application.yml`，支持多环境 Profile：

| Profile | 说明 |
|---------|------|
| `dev` | 本地开发环境（默认） |
| `docker` | Docker 容器环境 |
| `test` | 测试环境（H2 内存数据库） |

关键配置项（通过环境变量或配置文件设置）：

```yaml
# 数据库
spring.datasource.url=jdbc:mysql://localhost:3306/blog_system
spring.datasource.username=blog_user
spring.datasource.password=blog_password

# Redis
spring.data.redis.host=localhost
spring.data.redis.port=6379

# Elasticsearch
spring.elasticsearch.uris=http://localhost:9200

# RabbitMQ
spring.rabbitmq.host=localhost
spring.rabbitmq.port=5672
spring.rabbitmq.username=blog_user
spring.rabbitmq.password=blog_rabbit_password

# MinIO
minio.endpoint=http://localhost:9000
minio.access-key=minioadmin
minio.secret-key=minioadmin123
minio.bucket=blog-files

# JWT
jwt.secret=your-secret-key-change-in-production
jwt.expiration=86400000
```

### 前端配置

Vite 代理配置在 `frontend/vite.config.js`，开发时自动代理 `/api` 和 `/uploads` 到后端。

---

## API 文档

启动后端后访问 Swagger UI：`http://localhost:8080/swagger-ui/index.html`

### 主要 API 端点

#### 认证接口 `/api/auth`
| 方法 | 路径 | 说明 | 权限 |
|------|------|------|------|
| POST | `/api/auth/register` | 用户注册 | 公开 |
| POST | `/api/auth/login` | 用户登录 | 公开 |
| POST | `/api/auth/change-password` | 修改密码 | 登录 |

#### 文章接口 `/api/articles`
| 方法 | 路径 | 说明 | 权限 |
|------|------|------|------|
| GET | `/api/articles` | 文章列表（分页/分类/关键词） | 公开 |
| GET | `/api/articles/{id}` | 文章详情 | 公开 |
| GET | `/api/articles/{id}/tags` | 文章标签 | 公开 |
| GET | `/api/articles/search` | ES 全文搜索 | 公开 |
| GET | `/api/articles/popular` | 热门文章 Top N | 公开 |
| POST | `/api/articles/{id}/like` | 点赞 | 公开 |
| DELETE | `/api/articles/{id}/like` | 取消点赞 | 公开 |
| POST | `/api/articles` | 创建文章 | ADMIN |
| PUT | `/api/articles/{id}` | 更新文章 | ADMIN |
| DELETE | `/api/articles/{id}` | 删除文章 | ADMIN |
| GET | `/api/articles/admin/all` | 全部文章（含草稿） | ADMIN |
| POST | `/api/articles/admin/reindex` | 重建 ES 索引 | ADMIN |
| DELETE | `/api/articles/admin/batch` | 批量删除 | ADMIN |
| PUT | `/api/articles/admin/batch/status` | 批量修改状态 | ADMIN |

#### 项目接口 `/api/projects`
| 方法 | 路径 | 说明 | 权限 |
|------|------|------|------|
| GET | `/api/projects` | 项目列表 | 公开 |
| GET | `/api/projects/{id}` | 项目详情 | 公开 |
| POST | `/api/projects/{id}/like` | 点赞 | 公开 |
| POST/PUT/DELETE | `/api/projects/**` | 项目管理 | ADMIN |

#### 文档接口 `/api/documents`
| 方法 | 路径 | 说明 | 权限 |
|------|------|------|------|
| GET | `/api/documents` | 文档列表 | 公开 |
| GET | `/api/documents/{id}` | 文档详情 | 公开 |
| POST/PUT/DELETE | `/api/documents/**` | 文档管理 | ADMIN |

#### 导航接口 `/api/navigations`
| 方法 | 路径 | 说明 | 权限 |
|------|------|------|------|
| GET | `/api/navigations/public` | 公开导航列表 | 公开 |
| POST/PUT/DELETE | `/api/navigations/**` | 导航管理 | ADMIN |

#### 个人信息 `/api/profile`
| 方法 | 路径 | 说明 | 权限 |
|------|------|------|------|
| GET | `/api/profile/owner` | 博主公开信息 | 公开 |
| GET | `/api/profile/about` | 关于页面内容 | 公开 |
| GET | `/api/profile` | 当前用户信息 | 登录 |
| PUT | `/api/profile` | 更新个人信息 | 登录 |
| PUT | `/api/profile/about` | 更新关于页面 | ADMIN |

#### 统计接口 `/api/admin/statistics`
| 方法 | 路径 | 说明 | 权限 |
|------|------|------|------|
| GET | `/api/admin/statistics/dashboard` | 仪表盘数据 | ADMIN |
| GET | `/api/admin/statistics/overview` | 系统全览 | ADMIN |
| GET | `/api/admin/statistics/docker-status` | Docker 容器状态 | ADMIN |

---

## 部署指南

### 生产环境部署

```bash
# 1. 构建后端 JAR
mvn clean package -DskipTests

# 2. 构建前端
cd frontend && npm run build

# 3. 使用 Docker Compose 全量部署
cd ..
docker compose -f docker-compose.yml up -d --build
```

### 环境变量

部署时务必修改以下默认值：

| 变量 | 默认值 | 说明 |
|------|--------|------|
| `MYSQL_ROOT_PASSWORD` | `rootpassword` | ⚠️ 务必修改 |
| `MYSQL_PASSWORD` | `blog_password` | ⚠️ 务必修改 |
| `MINIO_ROOT_PASSWORD` | `minioadmin123` | ⚠️ 务必修改 |
| `RABBITMQ_DEFAULT_PASS` | `blog_rabbit_password` | ⚠️ 务必修改 |
| `jwt.secret` | 默认值 | ⚠️ 生产环境必须更换 |

### Nginx 反向代理示例

```nginx
server {
    listen 80;
    server_name your-domain.com;

    # 前端
    location / {
        proxy_pass http://127.0.0.1:80;
    }

    # 后端 API
    location /api/ {
        proxy_pass http://127.0.0.1:8080;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
    }

    # 文件上传
    location /uploads/ {
        proxy_pass http://127.0.0.1:8080;
    }
}
```

---

## 许可证

本项目基于 [GNU General Public License v3.0](https://www.gnu.org/licenses/gpl-3.0.html) 开源。

```
NekoBlog - 个人博客系统
Copyright (C) 2025-2026 Araminta Grace
```

---

<p align="center">
  Made with ❤️ by <a href="https://github.com/AramintaGrace">Araminta Grace</a>
</p>
