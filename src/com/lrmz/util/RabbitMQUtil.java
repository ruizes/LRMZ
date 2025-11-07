package com.lrmz.util;

import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Connection;
import com.rabbitmq.client.ConnectionFactory;

/**
 * RabbitMQ工具类
 */
public class RabbitMQUtil {
    private static ConnectionFactory connectionFactory;
    
    static {
        // 创建连接工厂
        connectionFactory = new ConnectionFactory();
        connectionFactory.setHost("localhost");
        connectionFactory.setPort(5672);
        connectionFactory.setVirtualHost("/");
        connectionFactory.setUsername("guest");
        connectionFactory.setPassword("guest");
    }
    
    /**
     * 获取连接
     */
    public static Connection getConnection() throws Exception {
        return connectionFactory.newConnection();
    }
    
    /**
     * 关闭连接和通道
     */
    public static void close(Channel channel, Connection connection) throws Exception {
        if (channel != null) {
            channel.close();
        }
        if (connection != null) {
            connection.close();
        }
    }
}
