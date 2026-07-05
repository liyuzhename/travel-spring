# 社交旅游推荐系统

> 本项目是一个基于**前后端分离**架构的社交旅游推荐系统。
> 前端采用 Vue 3 生态，后端采用 Spring Boot 3.2.5 + MyBatis-Plus。
> 前端仓库URL:https://github.com/liyuzhename/travel-vue

---

## 📖 目录

- [一、系统架构总览](#一系统架构总览)
- [二、基础环境要求](#二基础环境要求)
- [三、数据库与中间件配置](#三数据库与中间件配置)
- [四、后端服务安装与启动](#四后端服务安装与启动)
- [五、前端服务安装与启动](#五前端服务安装与启动)

---

## 一、系统架构总览

* **后端核心技术**：Spring Boot 3.2.5 + MyBatis-Plus + MySQL 8.0 + Redis + Spring Security + JWT (基于 Java 21)
* **前端核心技术**：Vue 3 + Element Plus + Vue Router 4 + Pinia + Vite (基于 Node.js)

**前后端通信机制：**
前端 (端口 `5173`) 通过 HTTP/JSON 与后端 REST API (端口 `8090`) 进行交互，接口通过 JWT 进行鉴权认证。

---

## 二、基础环境要求

请确保部署或开发机器上已安装以下依赖软件：

| 环境依赖 | 最低版本建议 | 核心用途 |
| :--- | :--- | :--- |
| **JDK** | 21 | 编译及运行 Spring Boot 后端应用 |
| **Maven** | 3.8+ | 后端依赖管理与项目构建 |
| **Node.js** | `>=20.19.0` 或 `>=22.12.0` | 运行 Vite 前端服务与 npm 包管理 |
| **MySQL** | 8.0+ | 核心业务数据存储 |
| **Redis** | 5.0+ | 存储会话状态及验证码缓存 |

---

## 三、数据库与中间件配置

系统强依赖 MySQL 和 Redis，请先完成此部分配置。

### 1. 启动 Redis
确保 Redis 服务已运行，默认监听 `6379` 端口。

### 2. 初始化 MySQL 数据库
进入后端源码目录 `sql/`，在 MySQL 中执行以下脚本：
1. 执行 `init.sql`。

---

## 四、后端服务安装与启动

1. **配置文件修改**
   编辑 `src/main/resources/application.yml`：
   * 配置 `spring.datasource.password` 为您的 MySQL root 密码。
   * 配置 `jwt.secret` 为自定义的复杂安全密钥。

2. **编译与运行**
   在后端项目根目录下执行：
   ```bash
   # 下载依赖并跳过测试打包
   mvn clean package -DskipTests
   
   # 启动 Spring Boot 后端服务
   mvn spring-boot:run

---

## 五、前端服务安装与启动

⚠️ 重要提醒： 由于开发环境配置了 Vite 的 API 代理，必须在后端启动完成后，再启动前端服务。

1. **安装依赖**
   在前端项目目录（charging_vue）下执行：
   ```bash
   npm install

3. **启动开发服务器**
   ```bash
   npm run dev
  
