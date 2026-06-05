# ============================================
# 第一阶段：构建阶段
# ============================================
FROM maven:3.9-eclipse-temurin-17-alpine AS builder

WORKDIR /build

# 先复制 pom.xml 以利用 Docker 缓存层
COPY pom.xml .
COPY .mvn .mvn
COPY mvnw .
COPY mvnw.cmd .

# 下载依赖（这一层会被缓存，除非 pom.xml 变化）
RUN mvn dependency:go-offline -B

# 复制源码并构建
COPY src src
RUN mvn clean package -DskipTests -B

# ============================================
# 第二阶段：运行阶段
# ============================================
FROM eclipse-temurin:17-jre-alpine

WORKDIR /app

# 创建上传目录
RUN mkdir -p /uploads

# 从构建阶段复制 JAR
COPY --from=builder /build/target/*.jar app.jar

# 暴露端口
EXPOSE 8080

# 启动应用 - 使用 docker profile
ENTRYPOINT ["java", "-jar", "/app/app.jar", "--spring.profiles.active=docker"]
