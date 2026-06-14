# Day 5 代码Review报告

> **Review人**: 成员A（组长/后端架构师）
> **Review时间**: 2026-06-12
> **Review范围**: 全体后端成员（成员A/B/C）已提交代码

---

## 1 整体评价

各成员代码风格整体规范，遵循了Spring Boot 3 + Jakarta EE + MyBatis-Plus的技术栈要求。以下列出需要改进的具体问题：

---

## 2 成员B代码Review（商品/订单/用户/认证模块）

### 2.1 ArticleCategoryController ⚠️ 需改进

**问题**: Controller直接使用实体类`ArticleCategory`作为请求参数，未遵循DTO/VO分离规范。

```java
// ❌ 当前写法：直接使用Entity作为请求体
public R<Void> add(@Valid @RequestBody ArticleCategory category)

// ✅ 建议：使用DTO接收请求参数
public R<Void> add(@Valid @RequestBody ArticleCategoryDTO dto)
```

**问题**: 权限标识过于笼统，所有操作都使用同一个权限标识`content:category`，无法精细化控制。

```java
// ❌ 当前写法
@RequiresPermission("content:category")

// ✅ 建议：按操作类型区分
@RequiresPermission("content:category:list")   // 列表查询
@RequiresPermission("content:category:add")     // 新增
@RequiresPermission("content:category:edit")    // 修改
@RequiresPermission("content:category:remove")  // 删除
```

### 2.2 ArticleCategoryService ⚠️ 需改进

**问题**: 异常构造使用`new BusinessException("分类ID不能为空")`，默认状态码为500，参数错误应使用400。

```java
// ❌ 当前写法
throw new BusinessException("分类ID不能为空");  // code=500

// ✅ 建议
throw new BusinessException(ResultCodeEnum.BAD_REQUEST, "分类ID不能为空");  // code=400
```

**建议**: `deleteCategory`方法应增加前置检查，如分类下是否有关联文章。

### 2.3 认证模块 ✅ 良好

- FrontLoginController、FrontAuthService逻辑清晰
- 验证码通过Redis存储，过期时间合理
- 密码使用BCrypt加密，安全性良好

### 2.4 订单管理 ✅ 良好

- OrderController接口定义清晰
- OrderService业务逻辑完整
- 建议：后续补充`@Transactional`注解到涉及多表更新的方法

---

## 3 成员C代码Review（营销/财务/内容/统计模块）

### 3.1 统计模块 ✅ 良好

- StatisticsController接口设计合理
- StatisticsService使用MyBatis-Plus的聚合查询能力

### 3.2 营销管理模块 ✅ 良好

- MarketingController统一管理秒杀/砍价/拼团
- CouponController接口规范
- 建议：后续为秒杀相关接口添加Redis分布式锁防止并发问题

### 3.3 财务管理 ✅ 良好

- FinanceController接口定义清晰
- 提现审核逻辑完整
- 建议：提现审核通过时增加余额校验

### 3.4 内容管理 ✅ 良好

- ArticleController接口规范
- 建议：文章内容使用富文本时注意XSS防护

---

## 4 成员A代码Review（系统配置/权限/安全模块）

### 4.1 SecurityConfig ✅ 良好

- 白名单路径配置正确
- CORS跨域配置完整
- JWT过滤器注册位置正确

### 4.2 系统配置模块 ✅ 良好

- SystemConfigController接口简洁
- SysConfigService支持批量更新
- 建议：后续集成CacheService对系统配置进行缓存

### 4.3 操作日志AOP ✅ 良好

- LogAspect切面实现规范
- @OperLog注解定义清晰

---

## 5 通用改进建议

| 序号 | 建议项 | 优先级 | 涉及成员 |
|:---:|--------|:------:|:--------:|
| 1 | Controller层统一使用DTO/VO，禁止直接使用Entity | P2 | B |
| 2 | 权限标识按`模块:资源:操作`格式细化 | P2 | B/C |
| 3 | 异常构造统一使用ResultCodeEnum枚举 | P3 | B/C |
| 4 | 涉及多表操作的方法补充@Transactional注解 | P1 | B/C |
| 5 | 秒杀/拼团接口后续需添加分布式锁 | P2 | C |
| 6 | 系统配置、商品分类等高频查询接口集成Redis缓存 | P2 | 全体 |
| 7 | 富文本内容入库前进行XSS过滤 | P1 | B/C |

---

## 6 新增缓存集成说明

Day 5已创建`CacheService`和`CacheConstants`公共缓存工具类，各成员后续可直接注入使用：

```java
@Autowired
private CacheService cacheService;

// 缓存商品信息
cacheService.cacheProduct(productId, productVO);

// 获取缓存
ProductVO cached = cacheService.getCachedProduct(productId, ProductVO.class);

// 缓存系统配置
cacheService.cacheConfig("shop_name", "聚商盈商城");

// 获取缓存配置
String shopName = cacheService.getCachedConfig("shop_name");
```

---

*报告结束*