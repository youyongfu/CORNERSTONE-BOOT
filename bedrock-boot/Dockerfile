# 使用 Debian slim 基础镜像
FROM openjdk:8-jre-slim

# 安装 fontconfig 和基础字体（验证码必需）
RUN apt-get update && apt-get install -y --no-install-recommends \
    fontconfig \
    fonts-dejavu-core \
    && rm -rf /var/lib/apt/lists/* \
    && fc-cache -fv

# 可选：如需中文验证码，安装中文字体
RUN apt-get install -y --no-install-recommends fonts-wqy-microhei && rm -rf /var/lib/apt/lists/*

# 设置 JVM 参数：开启 Headless 模式
ENV JAVA_OPTS="-Djava.awt.headless=true"

# 设置时区
ENV TZ=Asia/Shanghai

# 创建临时目录
VOLUME /tmp

# 复制 jar 包
COPY app.jar /bedrock.jar

# 暴露端口
EXPOSE 8082

# 启动命令（确保 JAVA_OPTS 生效）
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -Xmx256m -Djava.security.egd=file:/dev/./urandom -jar /bedrock.jar"]
