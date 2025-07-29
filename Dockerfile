# 使用官方OpenJDK运行时作为基础镜像
FROM openjdk:21-jdk-slim

# 设置维护者信息
LABEL maintainer="Message Distribution Service Team"

# 设置工作目录
WORKDIR /app

# 将构建好的JAR文件复制到容器中
COPY target/message-distribution-service-0.0.1-SNAPSHOT.jar app.jar

# 创建数据目录用于存储H2数据库文件
RUN mkdir -p /app/data

# 暴露端口
EXPOSE 8080

# 设置环境变量
ENV ADMIN_USERNAME=user
ENV ADMIN_PASSWORD=password
ENV SPRING_PROFILES_ACTIVE=default

# 运行应用
ENTRYPOINT ["java", "-jar", "app.jar"]