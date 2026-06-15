# 聚商盈一体化电商系统 — API 接口文档汇总

> **版本**: v2.0  
> **日期**: 2026-06-16  
> **接口总数**: 134+  
> **基础路径**: Admin 端 `/api/v1/admin/`，前台端 `/api/v1/front/`  
> **认证方式**: JWT Bearer Token（`Authorization: Bearer <token>`）  
> **在线文档**: 启动后端后访问 `http://localhost:8080/swagger-ui.html`（SpringDoc OpenAPI 3）

---

## 统一响应格式

```json
{
  "code": 200,
  "message": "操作成功",
  "data": { ... }
}
```

| 状态码 | 说明 |
|--------|------|
| 200 | 成功 |
| 400 | 请求参数错误 |
| 401 | 未认证（Token缺失或过期） |
| 403 | 无权限访问 |
| 404 | 资源不存在 |
| 500 | 服务器内部错误 |

---

## 一、Admin 端接口（管理后台）

> **认证**: 所有 Admin 端接口需携带 JWT Token，部分接口需要特定权限标识。

### 1.1 认证模块

**Controller**: `AdminLoginController`  
**路径前缀**: `/api/v1/admin`  
**权限**: 无需认证

| 方法 | 路径 | 说明 | 请求体 | 响应 |
|------|------|------|--------|------|
| POST | `/login` | 管理员登录 | `{username, password}` | `{token, userInfo}` |
| POST | `/logout` | 退出登录 | — | `R<Void>` |
| GET | `/info` | 获取当前管理员信息 | — | `{id, username, realName, avatar, roles, permissions}` |

---

### 1.2 系统管理模块

#### 1.2.1 角色管理

**Controller**: `SysRoleController`  
**路径前缀**: `/api/v1/admin/sys/role`  
**权限标识**: `sys:role`

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/list` | 角色列表（分页） |
| GET | `/{id}` | 角色详情 |
| POST | `/` | 新增角色 |
| PUT | `/{id}` | 编辑角色 |
| DELETE | `/{id}` | 删除角色 |
| PUT | `/{id}/status` | 更新角色状态 |
| GET | `/all` | 获取所有角色（下拉选择用） |

#### 1.2.2 管理员管理

**Controller**: `SysAdminController`  
**路径前缀**: `/api/v1/admin/sys/admin`  
**权限标识**: `sys:admin`

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/list` | 管理员列表（分页） |
| GET | `/{id}` | 管理员详情 |
| POST | `/` | 新增管理员 |
| PUT | `/{id}` | 编辑管理员 |
| DELETE | `/{id}` | 删除管理员 |

#### 1.2.3 菜单管理

**Controller**: `SysMenuController`  
**路径前缀**: `/api/v1/admin/sys/menu`  
**权限标识**: `sys:menu`

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/list` | 菜单列表 |
| GET | `/tree` | 菜单树形结构 |
| GET | `/{id}` | 菜单详情 |
| POST | `/` | 新增菜单 |
| PUT | `/{id}` | 编辑菜单 |
| DELETE | `/{id}` | 删除菜单 |

#### 1.2.4 系统配置

**Controller**: `SystemConfigController`  
**路径前缀**: `/api/v1/admin/system/config`  
**权限标识**: `sys:config`

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/list` | 系统配置列表 |
| PUT | `/` | 批量更新配置 |

#### 1.2.5 消息通知配置

**Controller**: `NotificationConfigController`  
**路径前缀**: `/api/v1/admin/notification/config`  
**权限标识**: `sys:notification`

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/list` | 通知配置列表 |
| PUT | `/{id}` | 更新通知配置 |
| PUT | `/channel/{id}` | 切换渠道开关 |

#### 1.2.6 操作日志

**路径前缀**: `/api/v1/admin/log`  
**权限标识**: `sys:log`

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/list` | 操作日志列表（AOP自动记录） |

---

### 1.3 用户管理模块

#### 1.3.1 用户管理

**Controller**: `UserController`  
**路径前缀**: `/api/v1/admin/user`  
**权限标识**: `user:list`

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/list` | 用户列表（分页+筛选） |
| GET | `/{id}` | 用户详情 |
| PUT | `/{id}` | 编辑用户信息 |
| PUT | `/batch/group` | 批量设置用户分组 |
| PUT | `/batch/tag` | 批量设置用户标签 |

#### 1.3.2 用户分组

**Controller**: `UserGroupController`  
**路径前缀**: `/api/v1/admin/user/group`  
**权限标识**: `user:group`

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/list` | 分组列表 |
| GET | `/{id}` | 分组详情 |
| POST | `/` | 新增分组 |
| PUT | `/{id}` | 编辑分组 |
| DELETE | `/{id}` | 删除分组 |

#### 1.3.3 用户标签

**Controller**: `UserTagController`  
**路径前缀**: `/api/v1/admin/user/tag`  
**权限标识**: `user:tag`

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/list` | 标签列表 |
| GET | `/{id}` | 标签详情 |
| POST | `/` | 新增标签 |
| PUT | `/{id}` | 编辑标签 |
| DELETE | `/{id}` | 删除标签 |

#### 1.3.4 用户等级

**Controller**: `UserLevelController`  
**路径前缀**: `/api/v1/admin/user/level`  
**权限标识**: `user:level`

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/list` | 等级列表 |
| GET | `/{id}` | 等级详情 |
| POST | `/` | 新增等级 |
| PUT | `/{id}` | 编辑等级 |
| DELETE | `/{id}` | 删除等级 |

---

### 1.4 商品管理模块

#### 1.4.1 商品管理

**Controller**: `ProductController`  
**路径前缀**: `/api/v1/admin/product`  
**权限标识**: `product:list`

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/list` | 商品列表（分页+筛选） |
| GET | `/{id}` | 商品详情 |
| POST | `/` | 新增商品 |
| PUT | `/{id}` | 编辑商品 |
| DELETE | `/{id}` | 删除商品 |
| PUT | `/{id}/status` | 商品上下架 |
| POST | `/import` | Excel导入商品（EasyExcel） |
| GET | `/export` | Excel导出商品 |

#### 1.4.2 商品分类

**Controller**: `CategoryController`  
**路径前缀**: `/api/v1/admin/category`  
**权限标识**: `product:category`

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/list` | 分类列表 |
| GET | `/tree` | 分类树形结构 |
| GET | `/{id}` | 分类详情 |
| POST | `/` | 新增分类 |
| PUT | `/{id}` | 编辑分类 |
| DELETE | `/{id}` | 删除分类 |
| PUT | `/{id}/status` | 分类显示/隐藏 |

#### 1.4.3 品牌管理

**Controller**: `BrandController`  
**路径前缀**: `/api/v1/admin/brand`  
**权限标识**: `product:brand`

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/list` | 品牌列表 |
| GET | `/{id}` | 品牌详情 |
| POST | `/` | 新增品牌 |
| PUT | `/{id}` | 编辑品牌 |
| DELETE | `/{id}` | 删除品牌 |

#### 1.4.4 评论管理

**Controller**: `CommentController`  
**路径前缀**: `/api/v1/admin/comment`  
**权限标识**: `product:comment`

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/list` | 评论列表 |
| GET | `/{id}` | 评论详情 |
| DELETE | `/{id}` | 删除评论 |

#### 1.4.5 商品保障服务

**Controller**: `ProductGuaranteeController`  
**路径前缀**: `/api/v1/admin/product/guarantee`  
**权限标识**: `product:guarantee`

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/list` | 保障服务列表 |
| GET | `/{id}` | 服务详情 |
| POST | `/` | 新增服务 |
| PUT | `/{id}` | 编辑服务 |
| DELETE | `/{id}` | 删除服务 |
| PUT | `/{id}/status` | 更新服务状态 |
| PUT | `/enable-all` | 启用全部服务 |

#### 1.4.6 商品采集

**Controller**: `ProductCollectController`  
**路径前缀**: `/api/v1/admin/product/collect`  
**权限标识**: `product:collect`

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | `/` | 采集商品（Mock） |
| POST | `/batch` | 批量采集 |
| POST | `/save` | 保存采集商品 |

---

### 1.5 订单管理模块

**Controller**: `OrderController`  
**路径前缀**: `/api/v1/admin/order`  
**权限标识**: `order:list`

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/list` | 订单列表（分页+状态筛选） |
| GET | `/{id}` | 订单详情 |
| PUT | `/{id}/ship` | 订单发货 |
| PUT | `/{id}/refund/approve` | 审核退款（通过） |
| PUT | `/{id}/refund/reject` | 审核退款（拒绝） |
| PUT | `/{id}/remark` | 订单备注 |
| GET | `/export` | Excel导出订单（支持status筛选） |

---

### 1.6 营销管理模块

#### 1.6.1 营销活动（秒杀/砍价/拼团）

**Controller**: `MarketingController`  
**路径前缀**: `/api/v1/admin/marketing`  
**权限标识**: `marketing:*`

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/seckill/list` | 秒杀活动列表 |
| GET | `/seckill/{id}` | 秒杀活动详情 |
| POST | `/seckill` | 新增秒杀活动 |
| PUT | `/seckill/{id}` | 编辑秒杀活动 |
| DELETE | `/seckill/{id}` | 删除秒杀活动 |
| GET | `/bargain/list` | 砍价活动列表 |
| GET | `/bargain/{id}` | 砍价活动详情 |
| POST | `/bargain` | 新增砍价活动 |
| PUT | `/bargain/{id}` | 编辑砍价活动 |
| DELETE | `/bargain/{id}` | 删除砍价活动 |
| GET | `/combination/list` | 拼团活动列表 |
| GET | `/combination/{id}` | 拼团活动详情 |
| POST | `/combination` | 新增拼团活动 |
| PUT | `/combination/{id}` | 编辑拼团活动 |
| DELETE | `/combination/{id}` | 删除拼团活动 |

#### 1.6.2 优惠券管理

**Controller**: `CouponController`  
**路径前缀**: `/api/v1/admin/coupon`  
**权限标识**: `marketing:coupon`

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/list` | 优惠券列表 |
| GET | `/{id}` | 优惠券详情 |
| POST | `/` | 新增优惠券 |
| PUT | `/{id}` | 编辑优惠券 |
| DELETE | `/{id}` | 删除优惠券 |

---

### 1.7 财务管理模块

**Controller**: `FinanceController`  
**路径前缀**: `/api/v1/admin/finance`  
**权限标识**: `finance:*`

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/withdraw/list` | 提现申请列表 |
| PUT | `/withdraw/{id}/approve` | 审核提现（通过） |
| PUT | `/withdraw/{id}/reject` | 审核提现（拒绝） |
| GET | `/balance/log` | 余额变动记录 |
| GET | `/commission/log` | 佣金记录 |
| GET | `/commission/overview` | 佣金概览 |

---

### 1.8 分销管理模块

**Controller**: `DistributionController`  
**路径前缀**: `/api/v1/admin/distribution`  
**权限标识**: `distribution:*`

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/config` | 获取分销配置 |
| PUT | `/config` | 更新分销配置 |
| GET | `/distributors` | 分销员列表 |
| GET | `/spreaders` | 推广人列表 |
| GET | `/orders` | 推广订单列表 |

---

### 1.9 内容管理模块

#### 1.9.1 文章管理

**Controller**: `ArticleController`  
**路径前缀**: `/api/v1/admin/article`  
**权限标识**: `content:article`

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/list` | 文章列表 |
| GET | `/{id}` | 文章详情 |
| POST | `/` | 新增文章 |
| PUT | `/{id}` | 编辑文章 |
| DELETE | `/{id}` | 删除文章 |

#### 1.9.2 文章分类

**Controller**: `ArticleCategoryController`  
**路径前缀**: `/api/v1/admin/article/category`  
**权限标识**: `content:category`

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/list` | 文章分类列表 |
| GET | `/{id}` | 分类详情 |
| POST | `/` | 新增分类 |
| PUT | `/{id}` | 编辑分类 |
| DELETE | `/{id}` | 删除分类 |

---

### 1.10 数据统计模块

**Controller**: `StatisticsController`  
**路径前缀**: `/api/v1/admin/statistics`  
**权限标识**: `statistics:*`

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/dashboard` | 控制台概览数据 |
| GET | `/history` | 历史统计数据 |
| GET | `/growth` | 环比增长率查询 |
| GET | `/product/rank` | 商品销量排行 |
| GET | `/product/rank/changes` | 排行变化趋势 |

---

### 1.11 装修管理模块

#### 1.11.1 页面模板

**Controller**: `PageTemplateController`  
**路径前缀**: `/api/v1/admin/page-template`  
**权限标识**: `decoration:page`

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/list` | 页面模板列表 |
| GET | `/{id}` | 模板详情 |
| POST | `/` | 新增模板 |
| PUT | `/{id}` | 编辑模板（JSON存储组件配置） |
| DELETE | `/{id}` | 删除模板 |
| PUT | `/{id}/publish` | 发布模板 |

#### 1.11.2 主题配置（一键换色）

**Controller**: `ThemeConfigController`  
**路径前缀**: `/api/v1/admin/theme`  
**权限标识**: `decoration:theme`

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/current` | 获取当前主题色 |
| PUT | `/` | 更新主题色 |
| GET | `/presets` | 获取预设主题列表（5种风格） |
| POST | `/apply/{id}` | 应用预设主题 |

#### 1.11.3 素材管理

**Controller**: `MaterialController`  
**路径前缀**: `/api/v1/admin/material`  
**权限标识**: `decoration:material`

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/list` | 素材列表 |
| GET | `/{id}` | 素材详情 |
| POST | `/` | 新增素材 |
| DELETE | `/{id}` | 删除素材 |

#### 1.11.4 素材分类

**Controller**: `MaterialCategoryController`  
**路径前缀**: `/api/v1/admin/material-category`  
**权限标识**: `decoration:material`

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/list` | 素材分类列表 |
| POST | `/` | 新增分类 |
| PUT | `/{id}` | 编辑分类 |
| DELETE | `/{id}` | 删除分类 |

#### 1.11.5 氛围图/活动边框

**Controller**: `AtmosphereController` / `FrameController`  
**路径前缀**: `/api/v1/admin/decoration/atmosphere`、`/api/v1/admin/decoration/frame`

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/list` | 列表（7个接口/每个Controller） |
| GET | `/{id}` | 详情 |
| POST | `/` | 新增 |
| PUT | `/{id}` | 编辑 |
| DELETE | `/{id}` | 删除 |
| PUT | `/{id}/status` | 状态切换 |
| GET | `/type/{type}` | 按类型查询 |

---

### 1.12 维护管理模块

**Controller**: `MaintenanceController`  
**路径前缀**: `/api/v1/admin/maintenance`  
**权限标识**: `maintenance:*`

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/express/list` | 物流公司列表 |
| GET | `/express/{id}` | 物流公司详情 |
| POST | `/express` | 新增物流公司 |
| PUT | `/express/{id}` | 编辑物流公司 |
| DELETE | `/express/{id}` | 删除物流公司 |

---

### 1.13 运费模板

**Controller**: `FreightTemplateController`  
**路径前缀**: `/api/v1/admin/freight-template`  
**权限标识**: `delivery:freight`

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/list` | 运费模板列表 |
| GET | `/{id}` | 模板详情 |
| POST | `/` | 新增模板 |
| PUT | `/{id}` | 编辑模板 |
| DELETE | `/{id}` | 删除模板 |

---

### 1.14 提货点管理

**Controller**: `PickupPointController`  
**路径前缀**: `/api/v1/admin/pickup-point`  
**权限标识**: `delivery:pickup`

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/list` | 提货点列表 |
| GET | `/{id}` | 提货点详情 |
| POST | `/` | 新增提货点 |
| PUT | `/{id}` | 编辑提货点 |
| DELETE | `/{id}` | 删除提货点 |

---

### 1.15 核销员管理

**Controller**: `VerifierController`  
**路径前缀**: `/api/v1/admin/verifier`  
**权限标识**: `delivery:verifier`

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/list` | 核销员列表 |
| GET | `/{id}` | 核销员详情 |
| POST | `/` | 新增核销员 |
| PUT | `/{id}` | 编辑核销员 |
| DELETE | `/{id}` | 删除核销员 |
| PUT | `/{id}/status` | 更新状态 |

---

### 1.16 文件上传

**Controller**: `FileUploadController`  
**路径前缀**: `/api/v1/admin/upload`

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | `/image` | 单图上传（支持裁剪） |
| POST | `/images` | 多图上传 |
| POST | `/video` | 视频上传 |
| DELETE | `/file` | 删除文件 |

---

## 二、前台端接口（用户端）

> **认证**: 带 🔒 标记的接口需携带 JWT Token；无标记的接口为公开访问或可选认证。

### 2.1 用户认证

**Controller**: `FrontLoginController`  
**路径前缀**: `/api/v1/front/auth`

| 方法 | 路径 | 说明 | 认证 |
|------|------|------|------|
| POST | `/login` | 手机号+验证码登录 | 公开 |
| POST | `/login/password` | 密码登录 | 公开 |
| POST | `/register` | 用户注册 | 公开 |
| POST | `/sms/send` | 发送验证码 | 公开 |
| POST | `/logout` | 退出登录 | 🔒 |

---

### 2.2 前台商品

**Controller**: `FrontProductController`  
**路径前缀**: `/api/v1/front/product`

| 方法 | 路径 | 说明 | 认证 |
|------|------|------|------|
| GET | `/list` | 商品列表（筛选+搜索+排序+分页） | 可选 |
| GET | `/{id}` | 商品详情 | 可选 |
| GET | `/category/tree` | 分类树形结构 | 公开 |
| GET | `/{id}/comments` | 商品评论列表 | 可选 |
| POST | `/{id}/favorite` | 收藏/取消收藏 | 🔒 |
| GET | `/favorite/list` | 我的收藏列表 | 🔒 |

---

### 2.3 前台购物车

**Controller**: `FrontCartController`  
**路径前缀**: `/api/v1/front/cart`  
**认证**: 🔒 全部接口需登录

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/list` | 购物车列表 |
| GET | `/count` | 购物车商品总数 |
| POST | `/add` | 添加购物车 |
| PUT | `/num` | 修改商品数量 |
| PUT | `/check` | 勾选/取消勾选 |
| DELETE | `/{id}` | 删除购物车商品 |

---

### 2.4 前台订单

**Controller**: `FrontOrderController`  
**路径前缀**: `/api/v1/front/order`  
**认证**: 🔒 全部接口需登录

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | `/create` | 创建订单 |
| POST | `/pay` | 订单支付 |
| GET | `/list` | 订单列表（Tab筛选） |
| GET | `/{id}` | 订单详情 |
| PUT | `/{id}/cancel` | 取消订单 |
| PUT | `/{id}/confirm` | 确认收货 |
| POST | `/{id}/refund` | 申请退款 |

---

### 2.5 前台收货地址

**Controller**: `FrontAddressController`  
**路径前缀**: `/api/v1/front/address`  
**认证**: 🔒 全部接口需登录

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/list` | 地址列表 |
| GET | `/{id}` | 地址详情 |
| POST | `/add` | 新增地址 |
| PUT | `/update` | 编辑地址 |
| DELETE | `/{id}` | 删除地址 |
| PUT | `/{id}/default` | 设为默认地址 |

---

### 2.6 前台用户中心

**Controller**: `FrontUserController`  
**路径前缀**: `/api/v1/front/user`  
**认证**: 🔒 全部接口需登录

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/info` | 获取用户信息（Redis缓存） |
| PUT | `/info` | 更新用户信息 |
| GET | `/balance/log` | 余额变动记录 |
| GET | `/commission/log` | 佣金记录 |
| GET | `/commission/info` | 佣金概览 |

---

### 2.7 前台营销活动

#### 2.7.1 秒杀

**Controller**: `FrontSeckillController`  
**路径前缀**: `/api/v1/front/seckill`

| 方法 | 路径 | 说明 | 认证 |
|------|------|------|------|
| GET | `/list` | 秒杀商品列表 | 可选 |
| GET | `/{id}` | 秒杀商品详情 | 可选 |
| POST | `/buy/{id}` | 秒杀抢购（Redis Lua预扣库存） | 🔒 |

#### 2.7.2 砍价

**Controller**: `FrontBargainController`  
**路径前缀**: `/api/v1/front/bargain`

| 方法 | 路径 | 说明 | 认证 |
|------|------|------|------|
| GET | `/list` | 砍价活动列表 | 可选 |
| POST | `/start/{id}` | 发起砍价 | 🔒 |
| POST | `/help/{id}` | 帮砍一刀 | 🔒 |
| GET | `/{id}` | 砍价详情 | 可选 |
| POST | `/buy/{id}` | 砍价成功下单 | 🔒 |

#### 2.7.3 拼团

**Controller**: `FrontCombinationController`  
**路径前缀**: `/api/v1/front/combination`

| 方法 | 路径 | 说明 | 认证 |
|------|------|------|------|
| GET | `/list` | 拼团商品列表 | 可选 |
| POST | `/start/{id}` | 开团 | 🔒 |
| POST | `/join/{id}` | 参团 | 🔒 |
| GET | `/{id}` | 拼团详情 | 可选 |

#### 2.7.4 优惠券

**Controller**: `FrontCouponController`  
**路径前缀**: `/api/v1/front/coupon`

| 方法 | 路径 | 说明 | 认证 |
|------|------|------|------|
| GET | `/list` | 可领取优惠券列表 | 可选 |
| POST | `/receive/{id}` | 领取优惠券 | 🔒 |
| GET | `/my` | 我的优惠券 | 🔒 |

---

### 2.8 前台积分/签到

**Controller**: `FrontIntegralController`  
**路径前缀**: `/api/v1/front/integral`  
**认证**: 🔒 全部接口需登录

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | `/sign` | 每日签到 |
| GET | `/sign/status` | 签到状态 |
| GET | `/log` | 积分明细 |

---

### 2.9 前台财务

**Controller**: `FrontFinanceController`  
**路径前缀**: `/api/v1/front/finance`  
**认证**: 🔒 全部接口需登录

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | `/recharge` | 余额充值（模拟） |
| GET | `/balance/log` | 余额变动记录 |
| GET | `/commission/log` | 佣金记录 |
| GET | `/commission/info` | 佣金概览 |

---

## 三、认证说明

### 3.1 JWT Token 获取

```bash
# 管理员登录
curl -X POST http://localhost:8080/api/v1/admin/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"123456"}'

# 响应
{"code":200,"data":{"token":"eyJhbGciOiJIUzI1NiJ9...","userInfo":{...}}}
```

### 3.2 使用 Token 访问接口

```bash
curl -X GET http://localhost:8080/api/v1/admin/product/list \
  -H "Authorization: Bearer eyJhbGciOiJIUzI1NiJ9..."
```

### 3.3 Token 过期处理

- Token 有效期：24小时
- 过期后返回 `{"code":401,"message":"Token已过期，请重新登录"}`
- 前端自动跳转登录页

---

## 四、分页参数规范

所有列表接口支持统一分页参数：

| 参数 | 类型 | 默认值 | 说明 |
|------|------|--------|------|
| page | int | 1 | 当前页码 |
| pageSize | int | 10 | 每页条数 |

分页响应格式：

```json
{
  "code": 200,
  "data": {
    "records": [...],
    "total": 100,
    "page": 1,
    "pageSize": 10
  }
}
```

---

## 五、错误码参考

| 错误码 | 说明 | 常见原因 |
|--------|------|----------|
| 400 | 请求参数错误 | 缺少必填字段、格式校验失败 |
| 401 | 未认证 | Token缺失、Token过期、Token无效 |
| 403 | 无权限 | 当前用户无该接口的访问权限 |
| 404 | 资源不存在 | ID不存在、路径错误 |
| 409 | 业务冲突 | 重复操作（如重复签到、重复领券） |
| 422 | 业务校验失败 | 库存不足、优惠券已使用、余额不足 |
| 500 | 服务器错误 | 数据库异常、未知错误 |

---

*文档结束 — API 接口文档汇总 v2.0*