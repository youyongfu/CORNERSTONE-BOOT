# 使用轻量级的 JDK 基础镜像
FROM openjdk:8-jdk-alpine

# 更新软件源并安装字体和 fontconfig
RUN apt-get update && apt-get install -y \
    fontconfig \
    fonts-dejavu-core \
    fonts-dejavu-extra \
    ttf-dejavu \
    ttf-freefont \
    --no-install-recommends \
    && rm -rf /var/lib/apt/lists/*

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
