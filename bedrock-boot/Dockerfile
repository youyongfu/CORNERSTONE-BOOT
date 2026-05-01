# 使用 Debian slim 基础镜像
FROM openjdk:8-jre-slim

# 安装 fontconfig 和基础字体（验证码必需）
RUN apt-get update && apt-get install -y --no-install-recommends \
    fontconfig \
    fonts-dejavu-core \
    && rm -rf /var/lib/apt/lists/* \
    && fc-cache -fv

# 安装中文字体
RUN apt-get install -y --no-install-recommends fonts-wqy-microhei && rm -rf /var/lib/apt/lists/*

# 设置时区
ENV TZ=Asia/Shanghai

# 创建临时目录
VOLUME /tmp

# 复制 jar 包
COPY app.jar /bedrock.jar

# 暴露端口
EXPOSE 8082

# 启动命令（确保 JAVA_OPTS 生效）
ENTRYPOINT ["java", "-Xmx256m", "-Djava.security.egd=file:/dev/./urandom", "-Djava.awt.headless=true", "-Dserver.address=0.0.0.0", "-jar", "/bedrock.jar"]


