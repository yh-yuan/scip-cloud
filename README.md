> 特别说明：源码、JDK、MySQL、Redis、Nacos、Seata、Sentinel等存放路径禁止包含中文、空格、特殊字符等

########

# 一 技术栈

- 主框架：`Spring Cloud Alibaba` + `Spring Boot` + `Spring Framework`
- 持久层框架：`MyBatis-Plus`
- JSON序列化: `Jackson`&`Fastjson`
- 缓存：`Redis`
- 数据库： `MySQL`(默认)、`SQLServer`、`Oracle`、`PostgreSQL`、`达梦数据库`、`人大金仓数据库`
- API网关：`SpringCloud Gateway`
- 服务注册&发现和配置中心: `Alibaba Nacos`
- 服务监控：`Spring Boot Admin`
- 服务消费：`OpenFeign`/`Dubbo RPC`
- 负载均衡：`Ribbon`
- 服务熔断：`Alibaba Sentinel`
- 项目构建：`Maven`
- 分布式事务：`Alibaba Seata`
- 消息队列：`Apache RocketMQ`(默认),`RabittMQ`,`Apache Kafka`
- 安全框架：`spring-cloud-security-oauth2`+`jwt`
- 链路追踪：`Apache SkyWalking`
- 模板引擎：`Velocity`
- 任务调度：`XXL-JOB`
- 即时通讯：`spring-boot-starter-websocket`
- AOP：`spring-boot-starter-aop`

# 二 配置推荐

- 开发环境：I5 CPU+16G内存
- 测试生产环境： 8核32G(最低要求)

# 三 环境要求

> 官方建议：JDK版本不低于 `1.8.0_281`版本，兼容JDK 8、JDK11，可使用`OpenJDK 8/11`、`Alibaba Dragonwell 8/`、`BiShengJDK 8/11`

> 【配置库】仅支持MySQL,【平台数据库】支持MySQL、SQLServer、Oracle、PostgreSQL、达梦数据库、人大金库数据库

> `Alibaba Dragonwell 8/11`下载地址：https://dragonwell-jdk.io

> `BiShengJDK 8/11`下载地址：https://www.hikunpeng.com/developer/devkit/compiler/jdk

> 在使用JDK11时需要把项目根目录下的`pom.xml`中的<java.version>改成`11`

| 项目                     | 推荐版本 | 说明                                     |
|------------------------| --- |----------------------------------------|
| IDEA                   | IDEA2020及以上版本 |                                        |
| JDK                    | 1.8.0_281及以上版本 | JAVA环境依赖(需配置环境变量)                      |
| Maven                  | 3.6.3及以上版本 | 项目构建(需配置环境变量)                          |
| Redis                  | 3.2.100(Windows)/4.0.x+(Linux,Mac) | 缓存                                     |
| MySQL                  | 5.7.x+ | 数据库任选一(默认)                             |
| SQLServer              | 2012+ | 数据库任选一                                 |
| Oracle                 | 11g+ | 数据库任选一                                 |
| PostgreSQL             | 12+ | 数据库任选一                                 |
| 达梦数据库                  | DM8 | 数据库任选一                                 |
| 人大金库                   | KingbaseES V8 R6 | 数据库任选一                                 |
| Nacos                  | v2.1.1 | scip-registry项目中的nacos-server          |
| Seata                  | v1.5.2 | scip-registry项目中的seata-server          |
| Sentinel(可选)           | v1.8.5 | scip-registry项目中的sentinel-server       |
| Spring-Boot-Admin(可选)  | 2.7.0 | scip-registry项目中的spring-boot-admin     |
| SkyWalking APM(可选)     | v9.2.0 | scip-registry项目中的apache-skywalking-apm |
| SkyWalking Agent (可选) | v8.12.0 | scip-registry项目中的skywalking-agent      |
| Apache RocketMQ(必需)    | 4.9.4 | scip-registry项目中的rocketmq              |

# 四 IDEA插件

- `Lombok`(必需)
- `Alibaba Java Coding Guidelines`
- `MybatisX`

# 五 Maven私服配置

> 因部分依赖在阿里云Maven私服、Maven官方无法下载

**依赖包差异**

- com.sqlserver:sqljdbc4:4.0
- com.oracle:ojdbc6:11.2.0
- com.dm:DmJdbcDriver18:1.8.0
- com.kingbase8:kingbase8-jdbc:2.0
- dingtalk-sdk-java:taobao-sdk-java-source:1.0
- dingtalk-sdk-java:taobao-sdk-java:1.0
- yozo:signclient:3.0.1

打开`maven`下`conf/settings.xml`x文件，
```xml
# 在<servers></servers>中添加如下内容
<server>
    <id>maven-releases</id>
    <username>scip-user</username>
    <password>HLrQ0MA%S1nE</password>
</server>
<server>
    <id>maven-snapshots</id>
    <username>scip-user</username>
    <password>HLrQ0MA%S1nE</password>
</server>

# 在<mirrors></mirrors>中添加
<mirror>
  <id>maven-snapshots</id>
  <mirrorOf>*</mirrorOf>
  <name>maven-snapshots</name>
  <url>https://repository.scipsoft.com/repository/maven-public/</url>
</mirror>
```
# 六 服务端口说明
| 服务名称              | 默认端口  | 描述                    |
|-------------------|-------|-----------------------|
| scip-gateway      | 30000 | 服务网关                  |
| scip-oauth        | 30001 | 认证服务                  |
| scip-system       | 30002 | 系统基础服务                |
| scip-visualdev    | 30003 | 可视化开发(在线开发、代码生成、门户设计) |
| scip-workflow     | 30004 | 工作流                   |
| scip-file         | 30005 | 文件服务                  |
| scip-tenant-server       | 30006 | 多租户服务                 |
| scip-datareport   | 30007 | 报表服务                  |
| scip-message      | 30008 | 消息中心                  |
| scip-scheduletask | 30009 | 任务调度(客户端)             |
| scip-permission   | 30010 | 权限服务                  |
| scip-visualdata   | 30011 | 数据大屏服务                |
| scip-app          | 30012 | 移动端服务                 |
| scip-form         | 30013 | 流程表单设计服务              |
| scip-extend       | 30019 | 扩展(系统内置示例)            |
| scip-example      | 30100 | 服务模板(参考示例)            |

# 七 开发环境

## 7.1 环境准备

> 开发环境以Windows 10为例

### 7.1.1 基础环境
| 项目 | 说明 |
| --- | --- |
| IDEA | 使用IDEA 2020及以上版本，也可以用eclipse等其他JAVA开发工具 |
| JDK | 1.8.0_281及以上版本 |
| Maven | 3.6.3及以上版本 |
| Redis | 3.2.100 |
| Navicat(可选) | 数据库管理工具 |
| RDM(可选) | Redis管理工具 |

### 7.1.2 关联项目
| 项目                | 说明                         |
|-------------------|----------------------------|
| scip-database     | 数据库脚本，包含【配置库】和【平台数据库】初始数据库 |
| scip-common       | 微服务基础依赖                    |
| scip-registry     | 微服务中间件                     |
| scip-scheduletask | 系统调度服务端(XXL-JOB引擎)         |
| scip-file-core-starter    | 文件服务核心工具包                  |
| scip-resourecs    | 静态资源                       |

## 7.2 初始化数据库

### 7.2.1 创建数据库

  分别创建【配置库】(如`scip-nacos`)和【平台数据库】(如`scip-cloud`)

### 7.2.2 导入数据库脚本

  将`/scip-database/java微服务/<版本>/java_nacos.sql`导入至上述创建的【配置库】中

  将`/scip-database/MySQL/<版本>/java_init.sql`导入至上述创建的【平台数据库】中

## 7.3 中间件部署

  详见`scip-registry`项目下相关中间件的`README.md`文档说明

### 7.4 准备依赖项目

#### 7.4.1 导入基础依赖

  详见`scip-common`项目中的`README.md`文档说明

#### 7.4.2 系统调度服务端

  详见`scip-scheduletask`项目中的`README.md`文档说明

#### 7.4.3 文件服务核心工具包

  详见`scip-file-core-starter`项目中的`README.md`文档说明

## 7.5 Nacos配置

  登录`Nacos`控制台，依次点击`配置管理`-`配置列表`，选择`develop`环境并调整以下配置

  - `datasource.yaml`：数据源及Redis配置
  - `resources.yaml`：静态资源配置
  - `tenant.yaml`：多租户配置(默认不需要配置)
  - `system-config.yaml`：系统基础配置
  - `datasource-scheduletask.yaml`：任务调度客户端数据源配置
  - `logger.yaml`：日志配置
  - `frame-config.yaml`：构架配置
  - `oauth.yaml`：单点登录(SSO)配置

### 7.5.1
  
  rocketmq启动

  - nohup sh bin/mqnamesrv -c conf/namesrv.properties &
  - nohup sh bin/mqbroker -n 0.0.0.0:30094 --enable-proxy &

## 7.6 项目启动

### 7.6.1 移动端服务

**端口配置**：/scip-app/scip-app-server/src/main/resources/application.yml

**服务配置**：/scip-app/scip-app-server/src/main/resources/bootstrap.yml

**启动类**：/scip-app/scip-app-server/src/main/java/scip/Application


### 7.6.3 扩展应用服务

**端口配置**：/scip-extend/scip-extend-server/src/main/resources/application.yml

**服务配置**：/scip-extend/scip-extend-server/src/main/resources/bootstrap.yml

**启动类**：/scip-extend/scip-extend-server/src/main/java/scip/ExtendApplication

### 7.6.4 文件服务

> 依赖`scip-file-core`项目

**端口配置**：/scip-file/scip-file-server/src/main/resources/application.yml

**服务配置**：/scip-file/scip-file-server/src/main/resources/bootstrap.yml

**启动类**：/scip-file/scip-file-server/src/main/java/scip/FileAplication

### 7.6.4 网关服务

**端口配置**：/scip-gateway/src/main/resources/application.yml

**服务配置**：/scip-gateway/src/main/resources/bootstrap.yml(环境配置，默认启用开发环境bootstrap-dev.yml)

**启动类**：/scip-gateway/src/main/java/scip/system/base/GatewayApplication

### 7.6.5 消息服务

> 需要配置MQ，默认使用RocketMQ

**端口配置**：/scip-message/scip-message-server/src/main/resources/application.yml

**服务配置**：/scip-message/scip-message-server/src/main/resources/bootstrap.yml

**启动类**：/scip-message/scip-message-server/src/main/java/scip/scipMessageApplication

### 7.6.6 认证服务

**端口配置**：/scip-oauth/scip-oauth-server/src/main/resources/application.yml

**服务配置**：/scip-oauth/scip-oauth-server/src/main/resources/bootstrap.yml

**启动类**：/scip-oauth/scip-oauth-server/src/main/java/scip/OauthApplication

### 7.6.7 权限服务

**端口配置**：/scip-permission/scip-permission-server/src/main/resources/application.yml

**服务配置**：/scip-permission/scip-permission-server/src/main/resources/bootstrap.yml

**启动类**：/scip-permission/scip-permission-server/src/main/java/scip/PermissionApplication

### 7.6.8 任务调度服务

> 依赖`scip-scheduletask`项目，并在`application.yml`修改任务调度服务端配置

**端口配置**：/scip-scheduletask/scip-scheduletask-server/src/main/resources/application.yml

**服务配置**：/scip-scheduletask/scip-scheduletask-server/src/main/resources/bootstrap.yml

**启动类**：/scip-scheduletask/scip-scheduletask-server/src/main/java/scip/ScheduleTaskApplication

### 7.6.9 系统服务

**端口配置**：/scip-system/scip-system-server/src/main/resources/application.yml

**服务配置**：/scip-system/scip-system-server/src/main/resources/bootstrap.yml

**启动类**：/scip-system/scip-system-server/src/main/java/scip/SystemApplication

### 7.6.10 文件服务

> 依赖`scip-file-core`项目

**端口配置**：/scip-file/scip-file-server/src/main/resources/application.yml

**服务配置**：/scip-file/scip-file-server/src/main/resources/bootstrap.yml

**启动类**：/scip-file/scip-file-server/src/main/java/scip/FileAplication

### 7.6.11 租户服务

> 默认不启用

**端口配置**：/scip-tenant-server/scip-oauth-server-server/src/main/resources/application.yml

**服务配置**：/scip-tenant-server/scip-oauth-server-server/src/main/resources/bootstrap.yml

**启动类**：/scip-tenant-server/scip-oauth-server-server/src/main/java/scip/TenantApplication


### 7.6.13 可视化开发服务

**端口配置**：/scip-visualdev/scip-visualdev-server/src/main/resources/application.yml

**服务配置**：/scip-visualdev/scip-visualdev-server/src/main/resources/bootstrap.yml

**启动类**：/scip-visualdev/scip-visualdev-server/src/main/java/scip/VisualdevApplication

### 7.6.14 工作流服务

**端口配置**：/scip-workflow/scip-workflow-server/src/main/resources/application.yml

**服务配置**：/scip-workflow/scip-workflow-server/src/main/resources/bootstrap.yml

**启动类**：/scip-workflow/scip-workflow-server/src/main/java/scip/WorkflowApplication

# 八 Swagger接口

## 8.1 全局(网关)

**访问地址**：http://localhost:30000/swagger-ui/

## 8.2 移动端服务

**访问地址**：http://localhost:30012/swagger-ui/

## 8.3 扩展应用服务

**访问地址**：http://localhost:30019/swagger-ui/

## 8.4 文件服务

**访问地址**：http://localhost:30005/swagger-ui/

## 8.5 消息服务

**访问地址**：http://localhost:30008/swagger-ui/

## 8.6 认证服务

**访问地址**：http://localhost:30001/swagger-ui/

## 8.7 权限服务

**访问地址**：http://localhost:30010/swagger-ui/

## 8.8 任务调度服务

**访问地址**：http://localhost:30009/swagger-ui/

## 8.9 系统服务

**访问地址**：http://localhost:30002/swagger-ui/

## 8.10 文件服务

**访问地址**：http://localhost:30005/swagger-ui/

## 8.11 租户服务

**访问地址**：http://localhost:30006/swagger-ui/

## 8.12 大屏服务

**访问地址**：http://localhost:30011/swagger-ui/

## 8.13 可视化开发服务

**访问地址**：http://localhost:30003/swagger-ui/

## 8.14 工作流服务

**访问地址**：http://localhost:30004/swagger-ui/
