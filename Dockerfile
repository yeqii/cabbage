# ========== Stage 1: Build ==========
FROM maven:3.9-eclipse-temurin-21-alpine AS builder
WORKDIR /build
COPY pom.xml .
COPY cabbage-start/pom.xml cabbage-start/
COPY cabbage-service/pom.xml cabbage-service/
COPY cabbage-dal/pom.xml cabbage-dal/
# 先下载依赖（利用 Docker 缓存层）
RUN mvn dependency:go-offline -B
# 拷贝源码并打包
COPY . .
RUN mvn clean package -DskipTests -B

# ========== Stage 2: Run ==========
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
# 从构建阶段拷贝 fat jar
COPY --from=builder /build/cabbage-start/target/*.jar app.jar
# 时区设置
RUN apk add --no-cache tzdata && \
    cp /usr/share/zoneinfo/Asia/Shanghai /etc/localtime && \
    echo "Asia/Shanghai" > /etc/timezone && \
    apk del tzdata
# 创建日志目录
RUN mkdir -p /app/logs
EXPOSE 7001
ENTRYPOINT ["java", \
    "-Djava.security.egd=file:/dev/./urandom", \
    "-Dfile.encoding=UTF-8", \
    "-jar", "app.jar"]
