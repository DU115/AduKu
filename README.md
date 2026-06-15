# 聚商盈 (UnionBiz) — 一体化电商系统

聚商盈是一套完整的电商解决方案，包含后端服务、管理后台前端和用户端 H5/小程序，覆盖商品管理、订单处理、营销活动、财务结算、内容管理等核心业务模块。

## 项目结构

```
UnionBiz/
├── BIZ_backend/                    # 后端服务（Spring Boot 多模块）
│   ├── union-biz-common/           # 公共模块（工具类、配置、异常处理）
│   ├── union-biz-service/          # 业务服务层（实体、Mapper、Service）
│   ├── union-biz-admin/            # 管理后台服务（Controller、安全认证、定时任务）
│   └── union-biz-app/              # C端应用服务（预留）
│
├── BIZ_frontend/                   # 前端项目
│   ├── union-biz-admin-web/        # 管理后台（Vue 3 + Element Plus + Vite）
│   └── union-biz-h5/               # 用户端 H5/小程序（UniApp）
│
└── DOC/                            # 项目文档
    ├── sql/                        # 数据库脚本
    ├── deploy/                     # 部署配置（Nginx、备份脚本）
    └── ref/                        # 需求文档、设计文档
```

## 技术栈

### 后端

| 技术 | 版本 | 说明 |
|------|------|------|
| Java | 17 | 运行环境 |
| Spring Boot | 3.2.5 | 核心框架 |
| MyBatis-Plus | 3.5.5 | ORM 框架 |
| MySQL | 8.0+ | 关系数据库 |
| Redis | - | 缓存与会话管理 |
| JWT (jjwt) | 0.12.5 | 身份认证 |
| SpringDoc OpenAPI 3 | 2.5.0 | API 文档 |
| EasyExcel | 3.3.4 | Excel 导入导出 |
| Hutool | 5.8.26 | 工具库 |
| Lombok | - | 代码简化 |

### 前端 - 管理后台

| 技术 | 版本 | 说明 |
|------|------|------|
| Vue | 3.5 | 核心框架 |
| Vite | 8.x | 构建工具 |
| Element Plus | 2.14 | UI 组件库 |
| Pinia | 3.x | 状态管理 |
| Vue Router | 5.x | 路由管理 |
| ECharts | 6.x | 数据可视化 |

### 前端 - 用户端 H5/小程序

| 技术 | 版本 | 说明 |
|------|------|------|
| UniApp | 3.0 (Vue 3) | 跨端框架 |
| Pinia | 2.x | 状态管理 |

## 环境要求

- **JDK** 17+
- **Maven** 3.8+
- **Node.js** 18+
- **MySQL** 8.0+
- **Redis** 6.0+

## 快速开始

### 1. 克隆项目

```bash
git clone https://github.com/DU115/AduKu.git
cd AduKu
```

### 2. 初始化数据库

```sql
-- 创建数据库
CREATE DATABASE union_biz DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;

-- 按顺序执行 SQL 脚本（位于 DOC/sql/ 目录）
SOURCE DOC/sql/00_init_all.sql;
SOURCE DOC/sql/01_system.sql;
SOURCE DOC/sql/02_user.sql;
SOURCE DOC/sql/03_product.sql;
SOURCE DOC/sql/04_order.sql;
SOURCE DOC/sql/05_cart.sql;
SOURCE DOC/sql/06_marketing.sql;
SOURCE DOC/sql/07_content.sql;
SOURCE DOC/sql/08_finance.sql;
SOURCE DOC/sql/09_distribution.sql;
SOURCE DOC/sql/10_decoration.sql;
SOURCE DOC/sql/11_delivery.sql;
SOURCE DOC/sql/12_maintenance.sql;
SOURCE DOC/sql/13_statistics.sql;
SOURCE DOC/sql/14_init_data.sql;
```

或者直接执行全量初始化脚本：

```sql
SOURCE DOC/sql/00_init_all.sql;
```

### 3. 配置后端

修改数据库和 Redis 连接配置：

```bash
# 管理后台服务配置
BIZ_backend/union-biz-admin/src/main/resources/application.yml
```

主要修改项：
- `spring.datasource.url` — 数据库地址
- `spring.datasource.username` — 数据库用户名
- `spring.datasource.password` — 数据库密码
- `spring.data.redis.host` — Redis 地址
- `spring.data.redis.password` — Redis 密码

### 4. 启动后端

```bash
cd BIZ_backend
mvn clean install
mvn spring-boot:run -pl union-biz-admin
```

启动成功后：
- API 服务：`http://localhost:8080`
- API 文档：`http://localhost:8080/swagger-ui.html`

### 5. 启动管理后台前端

```bash
cd BIZ_frontend/union-biz-admin-web
npm install
npm run dev
```

启动成功后访问：`http://localhost:5173`

### 6. 启动用户端 H5

```bash
cd BIZ_frontend/union-biz-h5
npm install
npm run dev:h5
```

启动成功后访问终端输出的地址（通常为 `http://localhost:5174`）

## 功能模块

### 管理后台

- **仪表盘** — 数据概览、趋势图表
- **商品管理** — 商品、分类、品牌、评价、保障服务
- **订单管理** — 订单列表、发货、退款
- **营销管理** — 优惠券、秒杀、拼团、砍价
- **内容管理** — 文章、文章分类
- **财务管理** — 资金流水、提现管理
- **用户管理** — 用户列表、用户分组、等级、标签
- **系统管理** — 管理员、角色、菜单、系统配置、运费模板、自提点、通知配置、核销员
- **装修管理** — 页面模板、氛围配置、素材、边框、主题

### 用户端 H5/小程序

- **首页** — 轮播、推荐商品
- **商品** — 分类浏览、搜索、详情
- **购物车** — 加购、结算
- **订单** — 下单、支付、订单列表、订单详情
- **个人中心** — 地址管理、收藏、余额、积分、优惠券、分销
- **营销活动** — 秒杀、拼团、砍价

## 团队协作

### 分支规范

- `main` — 主分支，保持稳定可运行
- `dev` — 开发分支，日常开发基于此分支
- `feature/*` — 功能分支，完成后合并到 `dev`

### 提交规范

```
feat: 新功能
fix: 修复 Bug
docs: 文档变更
style: 代码格式调整
refactor: 代码重构
test: 测试相关
chore: 构建/工具变更
```

## 部署

部署相关配置请参考 `DOC/deploy/` 目录：

- `DOC/deploy/DEPLOY.md` — 部署指南
- `DOC/deploy/nginx/union-biz.conf` — Nginx 配置
- `DOC/deploy/backup.sh` — 数据库备份脚本

## 项目文档

| 文档 | 路径 | 说明 |
|------|------|------|
| 部署文档 | `DOC/deploy/DEPLOY.md` | 完整部署指南 |
| 部署执行清单 | `DOC/deploy/部署执行清单.md` | 逐步部署操作清单 |
| API接口文档 | `DOC/API接口文档.md` | 134+接口汇总 |
| 模块开发文档 | `DOC/模块开发文档.md` | 后端/前端架构说明 |
| 营销操作手册 | `DOC/营销活动操作手册.md` | 营销活动操作指南 |
| 项目总结报告 | `DOC/项目总结报告.md` | 完成情况统计与总结 |
| 联调测试报告 | `DOC/test-report-day13-14.md` | 82/82 API测试通过 |
| 总体设计说明书 | `DOC/ref/总体设计说明书.md` | 系统架构设计 |
| 需求说明书 | `DOC/ref/需求说明书.md` | 项目需求分析 |
| 开发计划 | `DOC/ref/开发计划.md` | 15天开发计划与进度 |

## 项目状态

> **✅ 开发完成** — 3周15天开发周期已完成，联调测试82/82 API通过（100%），具备部署上线条件。
> 
> 详见 [项目总结报告](DOC/项目总结报告.md)

## 许可证

本项目仅供团队内部学习与开发使用。
