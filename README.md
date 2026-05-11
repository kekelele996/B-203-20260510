# 智慧旅游管理系统 (Smart Tourism Management System)

一款基于 Spring Boot 3 和 Vue 3 的前后端分离旅游管理系统。提供景点预约、酒店预订、站内公告以及完善的后台管理与统计分析功能。

## 🛠 技术栈
- **Frontend**: Vue 3 + TypeScript + Element Plus + Tailwind CSS + Pinia + Vite
- **Backend**: Java 17 + Spring Boot 3 + Spring Data JPA + MySQL Connector
- **DB**: MySQL 8.0
- **Vis**: Apache ECharts (统计报表)

## 🚀 快速启动 (Docker)
1. 确保 **Docker Desktop** 已运行。
2. 在项目根目录（包含 `docker-compose.yml`）执行：
   ```bash
   docker compose up --build
   ```
3. **访问前端**：[http://localhost](http://localhost) (默认 80 端口)
4. **访问后端接口文档**：[http://localhost:8080/swagger-ui/index.html](http://localhost:8080/swagger-ui/index.html)
5. **数据库连接**：`localhost:3308` (用户名: `root`, 密码: `password`)

## 🧪 测试账号
| 账号类型 | 用户名 | 密码 | 权限 |
| :--- | :--- | :--- | :--- |
| **管理员** | `admin` | `123456` | 后台管理、统计分析、资源增删改查 |
| **普通用户** | `user1` | `123456` | 浏览资源、提交预订、订单管理 |
> [!TIP]
> 普通用户也可以在前端注册页面点击“立即注册”创建新账号。

## 📸 功能介绍

### 🌟 前端门户
- **动态首页**：高颜值 Hero 屏，支持按分类筛选的热门景点推荐，最新公告快速预览。
- **景点探索**：支持模糊搜索与多场景分类（自然、人文、主题、博物馆等）联动筛选，支持在线预约。
- **酒店预订**：提供多维度排序（推荐、价格、评分）与分类筛选，模拟完整的预订确认流。
- **站内公告**：获取景区最新动态、活动及维护通知。
- **个人中心**：管理“我的预订”，支持订单支付模拟与取消。

### ⚙️ 后台管理 (Admin Only)
- **统计分析**：可视化仪表盘，包含用户增长、今日订单、总收入及景点分布饼图、访问趋势折线图。
- **资源管理**：
  - **景点/酒店管理**：支持图片的上传（或外链）、价格设置、标签分类等完整 CRUD 操作。
  - **公告管理**：发布景区实时动态。
- **用户/订单监控**：查看全站注册用户，监控订单状态及流转。

## 📂 项目目录
- `backend/`: 基于 Spring Boot 3 的 RESTful 服务。
- `frontend/`: 基于 Vue 3 的响应式现代前端界面。
- `docker-compose.yml`: 一键部署全栈环境。

## 💡 补充说明
- 本项目已实现**统一异常处理**与**全局 Loading 反馈**。
- 后台表单包含**前端校验机制**，确保数据准确。
- 采用**响应式设计**，适配市面主流屏幕尺寸。
