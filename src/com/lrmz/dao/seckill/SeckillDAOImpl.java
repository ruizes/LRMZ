package com.lrmz.dao.seckill;

import com.lrmz.dao.DAOException;
import com.lrmz.entity.SeckillGoods;
import com.lrmz.entity.SeckillOrder;
import com.lrmz.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * 秒杀DAO实现类
 */
public class SeckillDAOImpl implements ISeckillDAO {
    @Override
    public List<SeckillGoods> findAllSeckillGoods() throws DAOException {
        List<SeckillGoods> list = new ArrayList<>();
        String sql = "select * from seckill_goods where status = 1";
        Connection conn = DBUtil.getConnection();
        try {
            PreparedStatement pstat = conn.prepareStatement(sql);
            ResultSet rs = pstat.executeQuery();
            while (rs.next()) {
                list.add(createSeckillGoods(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
            throw new DAOException("查询所有秒杀商品失败！", e);
        } finally {
            DBUtil.colseConnection();
        }
        return list;
    }
    
    @Override
    public SeckillGoods findSeckillGoodsById(int seckillId) throws DAOException {
        Connection conn = DBUtil.getConnection();
        String sql = "select * from seckill_goods where seckill_id = ? and status = 1";
        try {
            PreparedStatement pstat = conn.prepareStatement(sql);
            pstat.setInt(1, seckillId);
            ResultSet rs = pstat.executeQuery();
            if (rs.next()) {
                return createSeckillGoods(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            throw new DAOException("根据ID查询秒杀商品失败！", e);
        } finally {
            DBUtil.colseConnection();
        }
        return null;
    }
    
    @Override
    public int reduceSeckillStock(int seckillId) throws DAOException {
        Connection conn = DBUtil.getConnection();
        String sql = "update seckill_goods set seckill_num = seckill_num - 1 where seckill_id = ? and seckill_num > 0";
        try {
            PreparedStatement pstat = conn.prepareStatement(sql);
            pstat.setInt(1, seckillId);
            return pstat.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
            throw new DAOException("扣减秒杀商品库存失败！", e);
        } finally {
            DBUtil.colseConnection();
        }
    }
    
    @Override
    public void createSeckillOrder(SeckillOrder order) throws DAOException {
        Connection conn = DBUtil.getConnection();
        String sql = "insert into seckill_order(seckill_order_id, seckill_id, goods_id, user_id, seckill_price, create_time, status) values(?, ?, ?, ?, ?, ?, ?)";
        try {
            conn.setAutoCommit(false);
            PreparedStatement pstat = conn.prepareStatement(sql);
            pstat.setString(1, order.getSeckillOrderId());
            pstat.setInt(2, order.getSeckillId());
            pstat.setInt(3, order.getGoodsId());
            pstat.setInt(4, order.getUserId());
            pstat.setDouble(5, order.getSeckillPrice());
            pstat.setTimestamp(6, new java.sql.Timestamp(order.getCreateTime().getTime()));
            pstat.setInt(7, order.getStatus());
            pstat.executeUpdate();
            conn.commit();
        } catch (SQLException e) {
            try {
                conn.rollback();
            } catch (SQLException e1) {
                e1.printStackTrace();
                throw new DAOException("创建秒杀订单回滚失败！", e1);
            }
            e.printStackTrace();
            throw new DAOException("创建秒杀订单失败！", e);
        } finally {
            DBUtil.colseConnection();
        }
    }
    
    @Override
    public SeckillOrder findSeckillOrderByUserIdAndSeckillId(int userId, int seckillId) throws DAOException {
        Connection conn = DBUtil.getConnection();
        String sql = "select * from seckill_order where user_id = ? and seckill_id = ?";
        try {
            PreparedStatement pstat = conn.prepareStatement(sql);
            pstat.setInt(1, userId);
            pstat.setInt(2, seckillId);
            ResultSet rs = pstat.executeQuery();
            if (rs.next()) {
                return createSeckillOrder(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            throw new DAOException("根据用户ID和秒杀ID查询秒杀订单失败！", e);
        } finally {
            DBUtil.colseConnection();
        }
        return null;
    }
    
    @Override
    public void updateSeckillOrderStatus(String seckillOrderId, int status) throws DAOException {
        Connection conn = DBUtil.getConnection();
        String sql = "update seckill_order set status = ? where seckill_order_id = ?";
        try {
            conn.setAutoCommit(false);
            PreparedStatement pstat = conn.prepareStatement(sql);
            pstat.setInt(1, status);
            pstat.setString(2, seckillOrderId);
            pstat.executeUpdate();
            conn.commit();
        } catch (SQLException e) {
            try {
                conn.rollback();
            } catch (SQLException e1) {
                e1.printStackTrace();
                throw new DAOException("更新秒杀订单状态回滚失败！", e1);
            }
            e.printStackTrace();
            throw new DAOException("更新秒杀订单状态失败！", e);
        } finally {
            DBUtil.colseConnection();
        }
    }
    
    private SeckillGoods createSeckillGoods(ResultSet rs) throws SQLException {
        SeckillGoods goods = new SeckillGoods();
        goods.setSeckillId(rs.getInt("seckill_id"));
        goods.setGoodsId(rs.getInt("goods_id"));
        goods.setSeckillNum(rs.getInt("seckill_num"));
        goods.setSeckillPrice(rs.getDouble("seckill_price"));
        goods.setStartTime(rs.getTimestamp("start_time"));
        goods.setEndTime(rs.getTimestamp("end_time"));
        goods.setStatus(rs.getInt("status"));
        return goods;
    }
    
    private SeckillOrder createSeckillOrder(ResultSet rs) throws SQLException {
        SeckillOrder order = new SeckillOrder();
        order.setSeckillOrderId(rs.getString("seckill_order_id"));
        order.setSeckillId(rs.getInt("seckill_id"));
        order.setGoodsId(rs.getInt("goods_id"));
        order.setUserId(rs.getInt("user_id"));
        order.setSeckillPrice(rs.getDouble("seckill_price"));
        order.setCreateTime(rs.getTimestamp("create_time"));
        order.setStatus(rs.getInt("status"));
        return order;
    }
}
