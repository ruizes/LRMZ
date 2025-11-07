package com.lrmz.util;

import org.redisson.Redisson;
import org.redisson.api.RedissonClient;
import org.redisson.config.Config;

/**
 * Redisson工具类，用于分布式锁
 */
public class RedissonUtil {
    private static RedissonClient redissonClient;
    
    static {
        // 创建Redisson配置
        Config config = new Config();
        config.useSingleServer()
            .setAddress("redis://localhost:6379")
            .setConnectionMinimumIdleSize(10)
            .setConnectionPoolSize(50)
            .setTimeout(3000);
        
        // 初始化Redisson客户端
        redissonClient = Redisson.create(config);
    }
    
    /**
     * 获取Redisson客户端
     */
    public static RedissonClient getRedissonClient() {
        return redissonClient;
    }
    
    /**
     * 关闭Redisson客户端
     */
    public static void shutdown() {
        if (redissonClient != null) {
            redissonClient.shutdown();
        }
    }
}
