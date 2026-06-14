# 聚商盈一体化电商系统 — 部署文档

> **版本**: v2.0  
> **作者**: 成员A（组长/后端架构师）  
> **日期**: 2026-06-14  
> **技术栈**: Spring Boot 3.2.x + JDK 17 + MySQL 8.0 + Redis 7.0 + Nginx 1.24+ + Vue 3 + Vite 5

---

## 1 环境要求

### 1.1 硬件要求

| 角色 | 最低配置 | 推荐配置 |
|------|----------|----------|
| 应用服务器 | 2核CPU、4GB内存、50GB SSD | 4核CPU、8GB内存、100GB SSD |
| 数据库服务器 | 2核CPU、4GB内存、100GB SSD | 4核CPU、16GB内存、500GB SSD |
| 缓存服务器 | 1核CPU、2GB内存 | 2核CPU、8GB内存 |

> **说明**: 本文档以单机部署为例（所有服务部署在同一台服务器上），推荐 4核8GB 5Mbps 云服务器。

### 1.2 软件要求

| 软件 | 版本 | 用途 |
|------|------|------|
| OpenJDK | 17 LTS | Java运行环境 |
| MySQL | 8.0+ | 关系型数据库 |
| Redis | 7.0+ | 缓存数据库 |
| Nginx | 1.24+ | 反向代理、静态资源服务 |
| Node.js | 18.x LTS | 前端构建环境（管理端） |
| npm | 9.x+ | 前端依赖管理 |

### 1.3 端口规划

| 端口 | 用途 | 说明 |
|------|------|------|
| 80 | Nginx HTTP | 管理端 + 用户端 Web 入口 |
| 443 | Nginx HTTPS | 生产环境 SSL |
| 3306 | MySQL | 数据库 |
| 6379 | Redis | 缓存服务 |
| 8080 | Admin模块 | 管理端API后端 |
| 8081 | App模块 | 用户端API后端 |

---

## 2 服务器基础环境安装

### 2.1 安装 JDK 17

```bash
# CentOS/RHEL
sudo yum install -y java-17-openjdk java-17-openjdk-devel

# Ubuntu/Debian
sudo apt install -y openjdk-17-jdk

# 验证安装
java -version

# 配置JAVA_HOME（添加到 /etc/profile 或 ~/.bashrc）
export JAVA_HOME=/usr/lib/jvm/java-17-openjdk
export PATH=$JAVA_HOME/bin:$PATH
source /etc/profile
```

### 2.2 安装 MySQL 8.0

```bash
# CentOS（使用MySQL官方YUM仓库）
sudo yum install -y https://dev.mysql.com/get/mysql80-community-release-el8-9.noarch.rpm
sudo yum install -y mysql-community-server
sudo systemctl start mysqld
sudo systemctl enable mysqld

# 获取初始密码
sudo grep 'temporary password' /var/log/mysqld.log

# 安全初始化
mysql_secure_installation

# 创建数据库
mysql -u root -p
```

```sql
CREATE DATABASE union_biz DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
-- 创建专用数据库用户（推荐）
CREATE USER 'unionbiz'@'localhost' IDENTIFIED BY 'YourStrongPassword123!';
GRANT ALL PRIVILEGES ON union_biz.* TO 'unionbiz'@'localhost';
FLUSH PRIVILEGES;
```

```bash
# 导入数据库脚本（按顺序执行）
mysql -u root -p union_biz < DOC/sql/create_tables.sql
mysql -u root -p union_biz < DOC/sql/day6_maintenance.sql
mysql -u root -p union_biz < DOC/sql/day6_member_c_marketing.sql
mysql -u root -p union_biz < DOC/sql/day7_front_modules.sql
mysql -u root -p union_biz < DOC/sql/day9_member_b_product_tags.sql
mysql -u root -p union_biz < DOC/sql/day9_init_data.sql
mysql -u root -p union_biz < DOC/sql/day9_db_optimization.sql
mysql -u root -p union_biz < DOC/sql/day11_theme_config.sql
```

### 2.3 安装 Redis 7.0

```bash
# CentOS
sudo yum install -y redis
sudo systemctl start redis
sudo systemctl enable redis

# Ubuntu
sudo apt install -y redis-server
sudo systemctl start redis-server
sudo systemctl enable redis-server

# 验证
redis-cli ping
# 返回 PONG 表示成功

# 生产环境建议配置密码
# 编辑 /etc/redis/redis.conf 或 /etc/redis.conf
# requirepass YourRedisPassword123!
```

### 2.4 安装 Nginx

```bash
# CentOS
sudo yum install -y nginx
sudo systemctl start nginx
sudo systemctl enable nginx

# Ubuntu
sudo apt install -y nginx
sudo systemctl start nginx
sudo systemctl enable nginx

# 验证
nginx -v
```

---

## 3 后端部署

### 3.1 创建部署目录

```bash
sudo mkdir -p /data/www/admin
sudo mkdir -p /data/www/h5
sudo mkdir -p /data/uploads
sudo mkdir -p /data/logs/union-biz-admin
sudo mkdir -p /data/logs/union-biz-app
sudo mkdir -p /data/backup/mysql
sudo mkdir -p /data/scripts

# 设置目录权限
sudo chown -R deploy:deploy /data
```

### 3.2 Maven打包

```bash
# 在项目根目录执行
cd /path/to/union-biz

# 清理并打包（跳过测试）
mvn clean package -DskipTests

# 打包产物：
# union-biz-admin/target/union-biz-admin-1.0.0.jar
# union-biz-app/target/union-biz-app-1.0.0.jar
```

### 3.3 配置生产环境环境变量

```bash
# 创建环境变量文件 /data/scripts/env.sh
cat > /data/scripts/env.sh << 'EOF'
#!/bin/bash
# 聚商盈电商系统 - 生产环境变量
# 请根据实际环境修改以下配置

# 数据库配置
export DB_HOST="127.0.0.1"
export DB_PORT="3306"
export DB_NAME="union_biz"
export DB_USERNAME="unionbiz"
export DB_PASSWORD="YourStrongPassword123!"

# Redis配置
export REDIS_HOST="127.0.0.1"
export REDIS_PORT="6379"
export REDIS_PASSWORD="YourRedisPassword123!"

# JWT密钥（必须修改！至少256位随机字符串）
export JWT_SECRET="请替换为随机生成的256位密钥字符串"

# 文件上传配置
export FILE_UPLOAD_PATH="/data/uploads"
export FILE_BASE_URL="https://api.example.com/uploads"
EOF

chmod +x /data/scripts/env.sh
```

### 3.4 部署后端服务

```bash
# 加载环境变量
source /data/scripts/env.sh

# 复制JAR包
cp union-biz-admin/target/union-biz-admin-*.jar /data/union-biz-admin.jar
cp union-biz-app/target/union-biz-app-*.jar /data/union-biz-app.jar

# 启动Admin模块（后台运行）
nohup java \
    -Xms512m -Xmx1024m \
    -XX:+UseZGC -XX:+ZGenerational \
    -XX:+HeapDumpOnOutOfMemoryError \
    -XX:HeapDumpPath=/data/logs/union-biz-admin/ \
    --add-opens java.base/java.lang=ALL-UNNAMED \
    -jar /data/union-biz-admin.jar \
    --spring.profiles.active=prod \
    > /data/logs/union-biz-admin/startup.log 2>&1 &

echo "Admin PID: $!"

# 启动App模块（后台运行）
nohup java \
    -Xms512m -Xmx1024m \
    -XX:+UseZGC -XX:+ZGenerational \
    -XX:+HeapDumpOnOutOfMemoryError \
    -XX:HeapDumpPath=/data/logs/union-biz-app/ \
    --add-opens java.base/java.lang=ALL-UNNAMED \
    -jar /data/union-biz-app.jar \
    --spring.profiles.active=prod \
    > /data/logs/union-biz-app/startup.log 2>&1 &

echo "App PID: $!"

# 验证服务启动
sleep 15
curl -s http://localhost:8080/v3/api-docs | head -c 100
# 注意：生产环境SpringDoc已关闭，应检查端口是否监听
netstat -tlnp | grep -E "8080|8081"
```

### 3.5 创建Systemd服务（推荐）

```bash
# Admin模块服务文件
sudo cat > /etc/systemd/system/union-biz-admin.service << 'EOF'
[Unit]
Description=UnionBiz Admin Service
After=network.target mysql.service redis.service

[Service]
Type=simple
User=deploy
EnvironmentFile=/data/scripts/env.sh
ExecStart=/usr/bin/java \
    -Xms512m -Xmx1024m \
    -XX:+UseZGC -XX:+ZGenerational \
    -XX:+HeapDumpOnOutOfMemoryError \
    -XX:HeapDumpPath=/data/logs/union-biz-admin/ \
    --add-opens java.base/java.lang=ALL-UNNAMED \
    -jar /data/union-biz-admin.jar \
    --spring.profiles.active=prod
ExecStop=/bin/kill -TERM $MAINPID
Restart=on-failure
RestartSec=10
StandardOutput=journal
StandardError=journal

[Install]
WantedBy=multi-user.target
EOF

# App模块服务文件
sudo cat > /etc/systemd/system/union-biz-app.service << 'EOF'
[Unit]
Description=UnionBiz App Service
After=network.target mysql.service redis.service

[Service]
Type=simple
User=deploy
EnvironmentFile=/data/scripts/env.sh
ExecStart=/usr/bin/java \
    -Xms512m -Xmx1024m \
    -XX:+UseZGC -XX:+ZGenerational \
    -XX:+HeapDumpOnOutOfMemoryError \
    -XX:HeapDumpPath=/data/logs/union-biz-app/ \
    --add-opens java.base/java.lang=ALL-UNNAMED \
    -jar /data/union-biz-app.jar \
    --spring.profiles.active=prod
ExecStop=/bin/kill -TERM $MAINPID
Restart=on-failure
RestartSec=10
StandardOutput=journal
StandardError=journal

[Install]
WantedBy=multi-user.target
EOF

# 启用并启动服务
sudo systemctl daemon-reload
sudo systemctl enable union-biz-admin union-biz-app
sudo systemctl start union-biz-admin union-biz-app

# 查看服务状态
sudo systemctl status union-biz-admin
sudo systemctl status union-biz-app
```

---

## 4 前端部署

### 4.1 管理端部署（Vue 3 + Vite）

```bash
# 进入管理端项目目录
cd union-biz-admin-web

# 安装依赖
npm install

# 修改生产环境API地址
# 编辑 .env.production（如不存在则创建）
cat > .env.production << 'EOF'
VITE_API_BASE_URL=https://api.example.com
VITE_APP_TITLE=聚商盈管理后台
EOF

# 构建生产包
npm run build

# 部署到Nginx目录
sudo cp -r dist/* /data/www/admin/
sudo chown -R nginx:nginx /data/www/admin
```

### 4.2 用户端H5部署（UniApp）

```bash
# 使用HBuilderX操作：
# 1. 打开 union-biz-h5 项目
# 2. 修改API地址配置（api/request.js 或 .env 文件中的BASE_URL）
# 3. 菜单 → 发行 → 网站-PC Web或H5
# 4. 构建产物目录：dist/build/h5

# 部署到Nginx目录
sudo cp -r dist/build/h5/* /data/www/h5/
sudo chown -R nginx:nginx /data/www/h5
```

---

## 5 Nginx配置

### 5.1 部署Nginx配置文件

```bash
# 复制配置文件
sudo cp DOC/deploy/nginx/union-biz.conf /etc/nginx/conf.d/union-biz.conf

# 检查配置语法
sudo nginx -t

# 重新加载Nginx配置
sudo systemctl reload nginx
```

### 5.2 修改域名配置

编辑 `/etc/nginx/conf.d/union-biz.conf`，将以下域名替换为实际域名：

- `admin.example.com` → 管理端实际域名
- `m.example.com` → 用户端H5实际域名

### 5.3 配置HTTPS（生产环境推荐）

1. 申请SSL证书（如 Let's Encrypt 或云服务商证书）
2. 将证书文件放置到 `/etc/nginx/ssl/` 目录
3. 修改Nginx配置，取消HTTPS相关配置的注释
4. 取消HTTP→HTTPS重定向配置的注释

---

## 6 数据库备份

### 6.1 部署备份脚本

```bash
# 复制备份脚本
sudo cp DOC/deploy/backup.sh /data/scripts/backup.sh
sudo chmod +x /data/scripts/backup.sh

# 配置定时任务（每天凌晨2点执行备份）
crontab -e
# 添加以下行：
0 2 * * * /data/scripts/backup.sh >> /data/backup/mysql/logs/cron.log 2>&1
```

### 6.2 手动执行备份

```bash
bash /data/scripts/backup.sh
```

### 6.3 恢复数据库

```bash
# 解压备份文件
gunzip /data/backup/mysql/union_biz_20260614_020000.sql.gz

# 恢复数据库
mysql -u root -p union_biz < /data/backup/mysql/union_biz_20260614_020000.sql
```

---

## 7 验证部署

### 7.1 后端服务验证

```bash
# 检查端口监听
netstat -tlnp | grep -E "8080|8081"

# 检查Admin模块健康状态
curl http://localhost:8080/api/v1/admin/login -X POST \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"123456"}'

# 检查App模块
curl http://localhost:8081/api/v1/front/product/list
```

### 7.2 前端访问验证

| 地址 | 验证内容 |
|------|----------|
| `http://admin.example.com` | 管理端登录页面 |
| `http://m.example.com` | 用户端H5首页 |
| `http://admin.example.com/api/v1/admin/login` | 管理端API代理 |

### 7.3 常见问题排查

| 问题 | 可能原因 | 解决方案 |
|------|----------|----------|
| 数据库连接失败 | 密码错误/MySQL未启动 | 检查环境变量和MySQL状态 |
| Redis连接失败 | Redis未启动/密码错误 | 检查Redis服务和配置 |
| 前端404 | Nginx配置错误 | 检查root路径和try_files |
| API 502 | 后端服务未启动 | 检查JAR包进程和日志 |
| 文件上传失败 | 目录权限/磁盘空间 | 检查/data/uploads权限 |
| JWT认证失败 | 生产环境JWT_SECRET未修改 | 重新生成并设置JWT_SECRET |
| ZGC不支持 | JDK版本低于17 | 升级JDK到17+ |

---

## 8 维护命令速查

```bash
# 服务管理
sudo systemctl start union-biz-admin     # 启动Admin
sudo systemctl stop union-biz-admin      # 停止Admin
sudo systemctl restart union-biz-admin   # 重启Admin
sudo systemctl status union-biz-admin    # 查看状态
sudo journalctl -u union-biz-admin -f    # 查看日志

sudo systemctl start union-biz-app       # 启动App
sudo systemctl stop union-biz-app        # 停止App
sudo systemctl restart union-biz-app     # 重启App

# Nginx管理
sudo nginx -t                            # 检查配置
sudo systemctl reload nginx              # 重载配置
sudo systemctl restart nginx             # 重启Nginx

# 数据库备份
bash /data/scripts/backup.sh             # 手动备份

# 日志查看
tail -f /data/logs/union-biz-admin/union-biz-admin.log
tail -f /data/logs/union-biz-app/union-biz-app.log

# 磁盘空间检查
df -h
du -sh /data/uploads/                    # 上传文件大小
du -sh /data/backup/mysql/               # 备份文件大小
```

---

*文档结束*