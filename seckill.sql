-- 秒杀商品表
CREATE TABLE `seckill_goods` (
  `seckill_id` int(11) NOT NULL AUTO_INCREMENT,
  `goods_id` int(11) NOT NULL,
  `seckill_num` int(11) NOT NULL COMMENT '秒杀库存数量',
  `seckill_price` decimal(10,2) NOT NULL COMMENT '秒杀价格',
  `start_time` datetime NOT NULL COMMENT '秒杀开始时间',
  `end_time` datetime NOT NULL COMMENT '秒杀结束时间',
  `status` tinyint(1) NOT NULL DEFAULT '1' COMMENT '状态：1-有效，0-无效',
  PRIMARY KEY (`seckill_id`),
  KEY `idx_goods_id` (`goods_id`),
  KEY `idx_start_time` (`start_time`),
  KEY `idx_end_time` (`end_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='秒杀商品表';

-- 秒杀订单表
CREATE TABLE `seckill_order` (
  `seckill_order_id` varchar(50) NOT NULL,
  `seckill_id` int(11) NOT NULL,
  `goods_id` int(11) NOT NULL,
  `user_id` int(11) NOT NULL,
  `seckill_price` decimal(10,2) NOT NULL COMMENT '秒杀价格',
  `create_time` datetime NOT NULL COMMENT '创建时间',
  `status` tinyint(1) NOT NULL DEFAULT '0' COMMENT '状态：0-待支付，1-已支付，2-已取消，3-已过期',
  PRIMARY KEY (`seckill_order_id`),
  UNIQUE KEY `idx_user_id_seckill_id` (`user_id`,`seckill_id`),
  KEY `idx_seckill_id` (`seckill_id`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='秒杀订单表';

-- 创建一个示例秒杀商品
INSERT INTO `seckill_goods` (`goods_id`, `seckill_num`, `seckill_price`, `start_time`, `end_time`, `status`) 
VALUES (1, 100, 9.90, '2023-01-01 00:00:00', '2025-12-31 23:59:59', 1);
