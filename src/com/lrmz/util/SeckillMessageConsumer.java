package com.lrmz.util;

import com.rabbitmq.client.*;
import com.lrmz.dao.DAOFactory;
import com.lrmz.dao.seckill.ISeckillDAO;
import com.lrmz.entity.SeckillOrder;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * 秒杀消息消费者
 */
public class SeckillMessageConsumer {
    // 秒杀订单队列
    private static final String SECKILL_ORDER_QUEUE = "seckill_order_queue";
    
    public static void main(String[] args) throws Exception {
        // 获取连接
        Connection connection = RabbitMQUtil.getConnection();
        final Channel channel = connection.createChannel();
        
        // 声明队列
        channel.queueDeclare(SECKILL_ORDER_QUEUE, true, false, false, null);
        
        // 设置每次只处理一条消息
        channel.basicQos(1);
        
        // 创建消费者
        DefaultConsumer consumer = new DefaultConsumer(channel) {
            @Override
            public void handleDelivery(String consumerTag, Envelope envelope, 
                                      AMQP.BasicProperties properties, byte[] body) throws java.io.IOException {
                
                String message = new String(body, "UTF-8");
                System.out.println("收到秒杀订单消息：" + message);
                
                try {
                    // 将JSON字符串转换为订单对象
                    ObjectMapper mapper = new ObjectMapper();
                    SeckillOrder order = mapper.readValue(message, SeckillOrder.class);
                    
                    // 处理订单（这里可以添加更多业务逻辑，如发券、通知等）
                    processSeckillOrder(order);
                    
                    // 手动确认消息
                    channel.basicAck(envelope.getDeliveryTag(), false);
                    System.out.println("处理秒杀订单成功：" + order.getSeckillOrderId());
                    
                } catch (Exception e) {
                    e.printStackTrace();
                    // 处理失败，拒绝消息并重新入队
                    channel.basicNack(envelope.getDeliveryTag(), false, true);
                    System.out.println("处理秒杀订单失败：" + message);
                }
            }
        };
        
        // 监听队列，手动确认消息
        channel.basicConsume(SECKILL_ORDER_QUEUE, false, consumer);
        System.out.println("秒杀订单消息消费者已启动");
    }
    
    /**
     * 处理秒杀订单
     */
    private static void processSeckillOrder(SeckillOrder order) throws Exception {
        ISeckillDAO seckillDAO = DAOFactory.getSeckillDAO();
        
        // 可以在这里添加更多业务逻辑，如：
        // 1. 发送优惠券
        // 2. 发送短信通知
        // 3. 更新用户积分
        // 4. 其他业务处理
        
        // 示例：更新订单状态为已处理
        seckillDAO.updateSeckillOrderStatus(order.getSeckillOrderId(), 1);
    }
}
