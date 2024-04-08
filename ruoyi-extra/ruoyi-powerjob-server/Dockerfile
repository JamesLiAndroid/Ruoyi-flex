# 使用官方的 Java 运行时作为父镜像
FROM registry.cn-qingdao.aliyuncs.com/yuzl1/jdk:21

# 将本地文件复制到容器中
COPY target/ruoyi-powerjob-server.jar /ruoyi-powerjob-server.jar

# 设置环境变量
ENV JAVA_OPTS="-Xmx1344M -Xms1344M -Xmn448M -XX:MaxMetaspaceSize=192M -XX:MetaspaceSize=192M"
# 时区设置
RUN echo "Asia/shanghai" > /etc/timezone

# 运行应用
ENTRYPOINT exec java ${JAVA_OPTS}  -Djava.security.egd=file:/dev/./urandom -jar /ruoyi-powerjob-server.jar
