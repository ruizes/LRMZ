package com.lrmz.util;

import redis.clients.jedis.Jedis;
import redis.clients.jedis.JedisPool;
import redis.clients.jedis.JedisPoolConfig;

import java.util.ResourceBundle;

/**
 * Redis工具类
 */
public class RedisUtil {
    private static JedisPool jedisPool;
    
    static {
        // 加载Redis配置
        ResourceBundle bundle = ResourceBundle.getBundle("redis");
        if (bundle == null) {
            throw new IllegalArgumentException("redis.properties not found!");
        }
        
        // 创建JedisPool配置
        JedisPoolConfig config = new JedisPoolConfig();
        config.setMaxTotal(Integer.parseInt(bundle.getString("redis.pool.maxTotal")));
        config.setMaxIdle(Integer.parseInt(bundle.getString("redis.pool.maxIdle")));
        config.setMaxWaitMillis(Long.parseLong(bundle.getString("redis.pool.maxWaitMillis")));
        config.setTestOnBorrow(Boolean.parseBoolean(bundle.getString("redis.pool.testOnBorrow")));
        
        // 创建JedisPool
        jedisPool = new JedisPool(config, bundle.getString("redis.host"), 
            Integer.parseInt(bundle.getString("redis.port")), 
            Integer.parseInt(bundle.getString("redis.timeout")));
    }
    
    /**
     * 获取Jedis实例
     */
    public static Jedis getJedis() {
        return jedisPool.getResource();
    }
    
    /**
     * 关闭Jedis实例
     */
    public static void closeJedis(Jedis jedis) {
        if (jedis != null) {
            jedis.close();
        }
    }
    
    /**
     * 预减库存
     * @param key 商品ID
     * @return 预减后的库存数量，-1表示库存不足
     */
    public static long preReduceStock(String key) {
        Jedis jedis = null;
        try {
            jedis = getJedis();
            // 使用Redis的decr命令原子性减库存
            Long result = jedis.decr(key);
            if (result != null && result >= 0) {
                return result;
            }
            return -1;
        } finally {
            closeJedis(jedis);
        }
    }
    
    /**
     * 恢复库存
     * @param key 商品ID
     */
    public static void restoreStock(String key) {
        Jedis jedis = null;
        try {
            jedis = getJedis();
            jedis.incr(key);
        } finally {
            closeJedis(jedis);
        }
    }
    
    /**
     * 设置库存
     * @param key 商品ID
     * @param stock 库存数量
     */
    public static void setStock(String key, long stock) {
        Jedis jedis = null;
        try {
            jedis = getJedis();
            jedis.set(key, String.valueOf(stock));
        } finally {
            closeJedis(jedis);
        }
    }
    
    /**
     * 获取库存
     * @param key 商品ID
     * @return 库存数量
     */
    public static long getStock(String key) {
        Jedis jedis = null;
        try {
            jedis = getJedis();
            String stock = jedis.get(key);
            return stock != null ? Long.parseLong(stock) : 0;
        } finally {
            closeJedis(jedis);
        }
    }
}
