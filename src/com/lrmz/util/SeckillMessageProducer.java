package com.lrmz.util;

import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Connection;
import com.lrmz.entity.SeckillOrder;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * 秒杀消息生产者
 */
public class SeckillMessageProducer {
    // 秒杀订单队列
    private static final String SECKILL_ORDER_QUEUE = "seckill_order_queue";
    
    // 死信队列
    private static final String SECKILL_DEAD_QUEUE = "seckill_dead_queue";
    
    // 死信交换机
    private static final String SECKILL_DEAD_EXCHANGE = "seckill_dead_exchange";
    
    // 死信路由键
    private static final String SECKILL_DEAD_ROUTING_KEY = "seckill_dead_routing_key";
    
    /**
     * 发送秒杀订单消息
     */
    public static void sendSeckillOrderMessage(SeckillOrder order) throws Exception {
        Connection connection = null;
        Channel channel = null;
        try {
            // 获取连接
            connection = RabbitMQUtil.getConnection();
            channel = connection.createChannel();
            
            // 声明死信交换机和死信队列
            channel.exchangeDeclare(SECKILL_DEAD_EXCHANGE, "direct", true);
            channel.queueDeclare(SECKILL_DEAD_QUEUE, true, false, false, null);
            channel.queueBind(SECKILL_DEAD_QUEUE, SECKILL_DEAD_EXCHANGE, SECKILL_DEAD_ROUTING_KEY);
            
            // 声明秒杀订单队列，并设置死信交换机
            java.util.Map<String, Object> arguments = new java.util.HashMap<>();
            arguments.put("x-dead-letter-exchange", SECKILL_DEAD_EXCHANGE);
            arguments.put("x-dead-letter-routing-key", SECKILL_DEAD_ROUTING_KEY);
            channel.queueDeclare(SECKILL_ORDER_QUEUE, true, false, false, arguments);
            
            // 将订单对象转换为JSON字符串
            ObjectMapper mapper = new ObjectMapper();
            String message = mapper.writeValueAsString(order);
            
            // 发送消息
            channel.basicPublish("", SECKILL_ORDER_QUEUE, null, message.getBytes());
            System.out.println("发送秒杀订单消息成功：" + message);
            
        } finally {
            RabbitMQUtil.close(channel, connection);
        }
    }
}
