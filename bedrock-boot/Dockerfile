# 使用轻量级的 JDK 基础镜像
FROM openjdk:8-jdk-alpine

# 安装必要字体和中文字体支持（Alpine 用 apk）
RUN apk add --no-cache \
    fontconfig \
    ttf-dejavu \
    ttf-freefont \
    ttf-liberation

# 可选：如果验证码需要中文，可以额外安装中文字体
RUN apk add --no-cache ttf-wqy-zenhei

# 设置时区
ENV TZ=Asia/Shanghai

# 创建一个临时目录
VOLUME /tmp

# 将用 Maven 打包好的 jar 包复制到镜像中，并重命名为 bedrock.jar
COPY app.jar /bedrock.jar

# 暴露你的 Spring Boot 应用端口
EXPOSE 8082

# 容器启动时运行的命令
ENTRYPOINT ["java","-Xmx256m","-Djava.security.egd=file:/dev/./urandom","-jar","/bedrock.jar"]
