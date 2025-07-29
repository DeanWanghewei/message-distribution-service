# Message Distribution Service

Message Distribution Service 是一个用于管理和分发消息到不同渠道的系统。它允许用户创建渠道组，并将消息发送到指定的组，系统会自动将消息转发到该组关联的所有渠道。

## 主要功能

1. **渠道管理**：
   - 创建和管理不同类型的消息渠道（如企业微信、Bark等）
   - 为每个渠道配置认证信息

2. **群组管理**：
   - 创建和管理消息群组
   - 将多个渠道关联到一个群组中

3. **消息分发**：
   - 通过REST API接收消息
   - 根据群组key将消息转发到关联的所有渠道
   - 消息记录和状态跟踪

4. **安全认证**：
   - 基于Spring Security的管理员认证
   - Web界面访问控制

## 技术栈

- Java 21
- Spring Boot 3.5.4
- Spring MVC
- Spring Security
- Spring Data JPA
- H2 Database (默认) / MySQL (可选)
- Thymeleaf 模板引擎
- Maven 构建工具

## 环境要求

- JDK 21 或更高版本
- Maven 3.x 或更高版本
- Docker (可选，用于容器化部署)

## 编译项目

使用Maven编译项目：

```bash
mvn clean compile
```

## 构建可执行JAR

```bash
mvn clean package
```

这将在 `target/` 目录下生成一个可执行的JAR文件。

## 环境变量设置

项目支持以下环境变量配置：

| 环境变量 | 描述 | 默认值 |
|---------|------|--------|
| `ADMIN_USERNAME` | 管理员用户名 | `user` |
| `ADMIN_PASSWORD` | 管理员密码 | `password` |

设置环境变量示例：
```bash
export ADMIN_USERNAME=myadmin
export ADMIN_PASSWORD=mypassword
```

## 运行应用

### 本地运行

```bash
mvn spring-boot:run
```

或者使用环境变量运行：
```bash
ADMIN_USERNAME=myadmin ADMIN_PASSWORD=mypassword mvn spring-boot:run
```

### 使用JAR文件运行

```bash
java -jar target/message-distribution-service-0.0.1-SNAPSHOT.jar
```

使用环境变量运行：
```bash
ADMIN_USERNAME=myadmin ADMIN_PASSWORD=mypassword java -jar target/message-distribution-service-0.0.1-SNAPSHOT.jar
```

## Docker部署

### 构建Docker镜像

项目根目录已包含Dockerfile，可以使用以下命令构建Docker镜像：

```bash
docker build -t message-distribution-service .
```

### 运行Docker容器

```bash
docker run -d \
  --name message-distribution-service \
  -p 8080:8080 \
  -e ADMIN_USERNAME=myadmin \
  -e ADMIN_PASSWORD=mypassword \
  message-distribution-service
```

### 使用Docker Compose (推荐)

创建 `docker-compose.yml` 文件：

```yaml
version: '3.8'
services:
  app:
    build: .
    ports:
      - "8080:8080"
    environment:
      - ADMIN_USERNAME=myadmin
      - ADMIN_PASSWORD=mypassword
    volumes:
      - ./data:/app/data  # 持久化H2数据库文件
```

运行服务：
```bash
docker-compose up -d
```

## 使用说明

### 访问Web界面

应用启动后，可通过以下URL访问Web界面：
- 主页: http://localhost:8080/
- 登录: http://localhost:8080/login
- 渠道管理: http://localhost:8080/channels
- 群组管理: http://localhost:8080/groups

默认管理员账号密码：
- 用户名: `user`
- 密码: `password`

### API接口

#### 发送消息到群组

```
POST /api/messages/forward/{groupKey}
Content-Type: application/json

{
  "content": "Markdown格式的消息内容"
}
```

响应示例：
```json
{
  "messageId": 1,
  "status": "Message queued for delivery",
  "timestamp": "2025-07-29T10:00:00"
}
```

## 数据库配置

### 默认配置 (H2 文件数据库)

项目默认使用H2文件数据库，数据存储在项目目录下的 `data` 文件夹中，确保数据在应用重启后仍然保留。

### 切换到MySQL

1. 在MySQL中创建数据库：
   ```sql
   CREATE DATABASE message_distribution;
   ```

2. 启动应用时激活mysql profile：
   ```bash
   mvn spring-boot:run -Dspring-boot.run.profiles=mysql
   ```
   
   或者使用环境变量：
   ```bash
   SPRING_PROFILES_ACTIVE=mysql mvn spring-boot:run
   ```

## 开发指南

### 项目结构

```
src/
├── main/
│   ├── java/
│   │   └── org/wei/messagedistributionservice/
│   │       ├── controller/     # 控制器层
│   │       ├── dao/            # 数据访问对象
│   │       ├── repository/     # Spring Data JPA仓库
│   │       ├── service/        # 业务逻辑层
│   │       └── conf/           # 配置类
│   └── resources/
│       ├── templates/          # Thymeleaf模板
│       └── application.properties  # 配置文件
```

### 添加新渠道类型

1. 在 `AuthType` 枚举中添加新的渠道类型
2. 在消息处理器中实现对应的消息发送逻辑

## 许可证

本项目采用MIT许可证，详情请见 [LICENSE](LICENSE) 文件。