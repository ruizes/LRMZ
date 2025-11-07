package com.lrmz.dao.seckill;

import com.lrmz.dao.DAOException;
import com.lrmz.entity.SeckillGoods;
import com.lrmz.entity.SeckillOrder;

import java.util.List;

/**
 * 秒杀DAO接口
 */
public interface ISeckillDAO {
    /**
     * 获取所有秒杀商品
     */
    List<SeckillGoods> findAllSeckillGoods() throws DAOException;
    
    /**
     * 根据ID获取秒杀商品
     */
    SeckillGoods findSeckillGoodsById(int seckillId) throws DAOException;
    
    /**
     * 扣减秒杀商品库存
     */
    int reduceSeckillStock(int seckillId) throws DAOException;
    
    /**
     * 创建秒杀订单
     */
    void createSeckillOrder(SeckillOrder order) throws DAOException;
    
    /**
     * 根据用户ID和秒杀ID查询秒杀订单
     */
    SeckillOrder findSeckillOrderByUserIdAndSeckillId(int userId, int seckillId) throws DAOException;
    
    /**
     * 更新秒杀订单状态
     */
    void updateSeckillOrderStatus(String seckillOrderId, int status) throws DAOException;
}
