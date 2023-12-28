# 基础镜像
FROM eclipse-temurin:8u352-b08-jre-centos7
LABEL maintainer=scip-team

# 设置时区
RUN ln -sf /usr/share/zoneinfo/Asia/Shanghai /etc/localtime \
	&& echo 'Asia/Shanghai' >/etc/timezone \
	&& yum clean all

# 指定运行时的工作目录
WORKDIR /scipsoft/scip-server/scip-datareport

# 将构建产物jar包拷贝到运行时目录中
COPY scip-datareport/report-console/target/*.jar ./scip-datareport.jar

# 指定容器内运行端口
EXPOSE 30007

# 指定容器启动时要运行的命令
ENTRYPOINT ["/bin/sh","-c","java -Dfile.encoding=utf8 -Djava.security.egd=file:/dev/./urandom -jar scip-datareport.jar"]