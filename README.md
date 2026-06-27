# Cabbage

基于 Spring Boot 4.x 的多模块后端服务项目，提供用户管理 CRUD 接口，集成 MyBatis-Plus、Swagger 文档、AOP 日志、事务管理等常用能力。

## 技术栈

| 技术 | 版本 | 说明 |
|------|------|------|
| Java | 21 | Zulu JDK |
| Spring Boot | 4.1.0 | Web 框架 |
| MyBatis-Plus | 3.5.15 | ORM 框架（mybatis-plus-spring-boot4-starter） |
| SpringDoc OpenAPI | 2.8.0 | Swagger 3 / OpenAPI 3.1 文档 |
| MySQL | 8.0 | 关系型数据库 |
| Lombok | 1.18.x | 简化 POJO 代码 |
| Commons Lang3 | 3.20.0 | 工具类库 |
| Logback | 内置 | 日志框架（控制台 + 文件 + 错误 + 调用日志） |

## 模块结构

```
cabbage/
├── pom.xml                          # 父 POM（版本管理）
├── cabbage-start/                   # 启动模块
│   ├── CabbageApplication.java      # 入口类
│   ├── controller/                  # REST 控制器
│   ├── interceptor/                 # 请求拦截器（UserInterceptor）
│   └── config/                      # 配置（Swagger、异常处理、WebMvc）
├── cabbage-service/                 # 业务逻辑模块
│   ├── UserService.java             # 服务接口
│   ├── impl/                        # 服务实现
│   ├── annotation/                  # 自定义注解（@TimeLog）
│   ├── aspect/                      # AOP 切面（TimeLogAspect）
│   ├── context/                     # 线程上下文（UserContext / ThreadLocal）
│   └── request/                     # 请求响应封装（Request、Result、PageDTO、PageResult、ResultCode）
├── cabbage-dal/                     # 数据访问模块
│   ├── entity/                      # 实体类（User）
│   ├── mapper/                      # MyBatis-Plus Mapper（UserMapper）
│   └── config/                      # MyBatis-Plus 配置（分页插件、自动填充、事务）
├── doc/                             # 数据库脚本
│   ├── schema.sql                   # 建表语句
│   └── data.sql                     # 测试数据
├── Dockerfile                       # Docker 镜像构建
└── docker-compose.yml               # 一键部署（App + MySQL）
```

## API 接口

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | /api/user/list | 分页查询用户 |
| POST | /api/user/query | 条件查询用户 |
| GET | /api/user/get/{id} | 根据 ID 查询 |
| POST | /api/user/create | 创建用户 |
| POST | /api/user/update | 更新用户 |
| DELETE | /api/user/delete/{id} | 删除用户 |

请求统一使用 `Request<T>` 包装，响应统一使用 `Result<T>` 包装。分页查询使用 `PageDTO` 传参，返回 `PageResult<T>`。

### 请求示例

**分页查询：**
```json
POST /api/user/list
Content-Type: application/json
X-USER-ID: 1

{
  "pageNum": 1,
  "pageSize": 10
}
```

**创建用户：**
```json
POST /api/user/create
Content-Type: application/json

{
  "data": {
    "username": "新用户",
    "email": "test@example.com",
    "age": 25,
    "role": 2
  }
}
```

**响应格式：**
```json
{
  "code": 0,
  "message": "操作成功",
  "data": { ... }
}
```

`code=0` 表示成功，其他值参见 `ResultCode` 枚举。

## 本地开发

### 前置条件

- JDK 21+
- Maven 3.9+
- MySQL 8.0（本地或 Docker）

### 1. 准备数据库

```bash
# Docker 方式启动 MySQL
docker run -d --name db-mysql -p 3306:3306 \
  -e MYSQL_ROOT_PASSWORD=123456 \
  mysql:8.0

# 创建数据库和表
mysql -h 127.0.0.1 -u root -p123456 < doc/schema.sql
mysql -h 127.0.0.1 -u root -p123456 cabbage < doc/data.sql
```

### 2. 启动项目

```bash
# 编译打包
mvn clean package -DskipTests

# 启动
cd cabbage-start
mvn spring-boot:run
```

服务启动后访问：
- API 地址：http://localhost:7001
- Swagger 文档：http://localhost:7001/swagger-ui.html

## Docker 部署

### 方式一：docker-compose（推荐）

一键启动 App + MySQL：

```bash
docker-compose up -d --build
```

启动后：
- 应用地址：http://localhost:7001
- Swagger 文档：http://localhost:7001/swagger-ui.html
- MySQL：localhost:3306（root / 123456）

docker-compose 会自动执行 `doc/schema.sql` 初始化表结构，并通过环境变量覆盖数据库连接地址指向容器内的 MySQL。

### 方式二：单独构建镜像

```bash
# 构建镜像
docker build -t cabbage:latest .

# 运行容器（需要外部 MySQL）
docker run -d --name cabbage -p 7001:7001 \
  -e SPRING_DATASOURCE_URL="jdbc:mysql://host.docker.internal:3306/cabbage?useUnicode=true&characterEncoding=utf-8&serverTimezone=Asia/Shanghai" \
  -e SPRING_DATASOURCE_USERNAME=root \
  -e SPRING_DATASOURCE_PASSWORD=123456 \
  cabbage:latest
```

### Dockerfile 说明

采用多阶段构建：
1. **构建阶段**（maven:3.9-eclipse-temurin-21-alpine）：编译打包，依赖层独立缓存加速二次构建
2. **运行阶段**（eclipse-temurin:21-jre-alpine）：仅包含 JRE 和 fat jar，镜像体积约 200MB

支持通过环境变量覆盖配置，无需重新构建镜像：
```bash
# 修改端口
-e SERVER_PORT=8080

# 修改数据库连接
-e SPRING_DATASOURCE_URL="jdbc:mysql://..."
-e SPRING_DATASOURCE_USERNAME=...
-e SPRING_DATASOURCE_PASSWORD=...
```

## 日志

项目使用 Logback 进行日志管理，配置文件位于 `cabbage-start/src/main/resources/logback-spring.xml`。

| 文件 | 说明 |
|------|------|
| logs/cabbage.log | 全量日志（按天滚动，保留 30 天） |
| logs/cabbage-error.log | 仅 ERROR 级别日志 |
| logs/cabbage-call.log | @TimeLog 方法调用统计（方法名、耗时、成功/失败） |

## 用户身份传递

请求 Header 中传入 `X-USER-ID`，`UserInterceptor` 会自动查询用户信息并存入 `UserContext`（ThreadLocal），业务代码中直接获取：

```java
User currentUser = UserContext.get();
Long userId = UserContext.getUserId();
```

请求结束后自动清除 ThreadLocal，防止内存泄漏。
