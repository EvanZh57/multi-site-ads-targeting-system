# syntax=docker/dockerfile:1
# 多阶段构建：阶段一用 Maven 编译指定模块，阶段二用 JRE 运行。
# 通过 build arg MODULE 指定要构建的服务模块（sso/ecommerce/adplatform/media-news/media-weibo/media-douyin）。
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app

# 先复制全部 pom 下载依赖，形成缓存层（源码不变时不会重新下载）
COPY pom.xml ./
COPY common/pom.xml common/
COPY sso/pom.xml sso/
COPY ecommerce/pom.xml ecommerce/
COPY adplatform/pom.xml adplatform/
COPY media-news/pom.xml media-news/
COPY media-weibo/pom.xml media-weibo/
COPY media-douyin/pom.xml media-douyin/
RUN mvn -B -q dependency:go-offline

# 复制源码并编译指定模块（-am 一并编译其依赖的 common）
COPY common/src common/src
COPY sso/src sso/src
COPY ecommerce/src ecommerce/src
COPY adplatform/src adplatform/src
COPY media-news/src media-news/src
COPY media-weibo/src media-weibo/src
COPY media-douyin/src media-douyin/src
ARG MODULE
RUN mvn -B -q -pl ${MODULE} -am package -DskipTests

FROM eclipse-temurin:17-jre
WORKDIR /app
ARG MODULE
COPY --from=build /app/${MODULE}/target/${MODULE}-1.0.0.jar app.jar
ENV JAVA_OPTS="-Xmx256m -XX:+UseSerialGC"
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
