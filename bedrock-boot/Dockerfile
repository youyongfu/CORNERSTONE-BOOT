# 使用轻量级的 JDK 基础镜像
FROM openjdk:8-jdk-alpine

# 安装 fontconfig 和基础字体（Debian/Ubuntu 系）
RUN apt-get update && apt-get install -y --no-install-recommends \
    fontconfig \
    fonts-dejavu-core \
    && rm -rf /var/lib/apt/lists/*

# 可选：如需中文验证码，安装中文字体（如文泉驿微米黑）
RUN apt-get install -y fonts-wqy-microhei

# 设置 JVM 参数：开启 Headless 模式
ENV JAVA_OPTS="-Djava.awt.headless=true"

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
