# 项目依赖说明

## 1. 安全加密模块依赖

### BCrypt加密
- **jbcrypt-0.4.jar**
- 下载地址：https://mvnrepository.com/artifact/org.mindrot/jbcrypt/0.4

### SM4国密加密
- **bcprov-jdk15on-1.70.jar**
- **bcpkix-jdk15on-1.70.jar**
- 下载地址：https://www.bouncycastle.org/latest_releases.html

## 2. 秒杀架构模块依赖

### Redis客户端
- **jedis-3.7.0.jar**
- 下载地址：https://mvnrepository.com/artifact/redis.clients/jedis/3.7.0

### Redisson分布式锁
- **redisson-3.16.8.jar**
- 下载地址：https://mvnrepository.com/artifact/org.redisson/redisson/3.16.8

### RabbitMQ客户端
- **amqp-client-5.14.2.jar**
- 下载地址：https://mvnrepository.com/artifact/com.rabbitmq/amqp-client/5.14.2

### Jackson JSON处理
- **jackson-databind-2.13.3.jar**
- **jackson-core-2.13.3.jar**
- **jackson-annotations-2.13.3.jar**
- 下载地址：https://mvnrepository.com/artifact/com.fasterxml.jackson.core/jackson-databind/2.13.3

### Seata分布式事务
- **seata-all-1.5.2.jar**
- 下载地址：https://mvnrepository.com/artifact/io.seata/seata-all/1.5.2

## 安装说明

将所有下载的JAR文件复制到项目的 `WebRoot/WEB-INF/lib` 目录下。

## 配置说明

1. **Redis配置**：修改 `src/redis.properties` 文件，配置Redis服务器信息
2. **RabbitMQ配置**：修改 `src/com/lrmz/util/RabbitMQUtil.java` 文件，配置RabbitMQ服务器信息
3. **Redisson配置**：修改 `src/com/lrmz/util/RedissonUtil.java` 文件，配置Redis服务器信息
4. **SM4密钥配置**：修改 `src/com/lrmz/util/EncryptionUtil.java` 文件中的SM4_KEY和SM4_IV

## 数据库说明

执行 `seckill.sql` 文件创建秒杀相关的数据库表。
