package com.lrmz.action.seckill;

import com.lrmz.action.BaseAction;
import com.lrmz.dao.DAOException;
import com.lrmz.dao.DAOFactory;
import com.lrmz.dao.seckill.ISeckillDAO;
import com.lrmz.entity.SeckillGoods;
import com.lrmz.entity.SeckillOrder;
import com.lrmz.entity.User;

import java.util.Date;
import java.util.List;

/**
 * 秒杀Action类
 */
public class SeckillAction extends BaseAction {
    private static final long serialVersionUID = 1L;
    
    private int seckillId;
    private String message;
    private List<SeckillGoods> seckillGoodsList;
    private SeckillGoods seckillGoods;
    
    public int getSeckillId() {
        return seckillId;
    }
    
    public void setSeckillId(int seckillId) {
        this.seckillId = seckillId;
    }
    
    public String getMessage() {
        return message;
    }
    
    public void setMessage(String message) {
        this.message = message;
    }
    
    public List<SeckillGoods> getSeckillGoodsList() {
        return seckillGoodsList;
    }
    
    public void setSeckillGoodsList(List<SeckillGoods> seckillGoodsList) {
        this.seckillGoodsList = seckillGoodsList;
    }
    
    public SeckillGoods getSeckillGoods() {
        return seckillGoods;
    }
    
    public void setSeckillGoods(SeckillGoods seckillGoods) {
        this.seckillGoods = seckillGoods;
    }
    
    /**
     * 显示所有秒杀商品
     */
    public String showSeckillGoods() {
        ISeckillDAO seckillDAO = DAOFactory.getSeckillDAO();
        try {
            seckillGoodsList = seckillDAO.findAllSeckillGoods();
            return "success";
        } catch (DAOException e) {
            e.printStackTrace();
            setMessage("获取秒杀商品列表失败");
            return "error";
        }
    }
    
    /**
     * 执行秒杀
     */
    public String executeSeckill() {
        // 1. 验证用户是否登录
        User user = (User) session.get("user");
        if (user == null) {
            setMessage("请先登录");
            return "login";
        }
        
        // 2. 验证秒杀商品是否存在
        ISeckillDAO seckillDAO = DAOFactory.getSeckillDAO();
        try {
            seckillGoods = seckillDAO.findSeckillGoodsById(seckillId);
            if (seckillGoods == null) {
                setMessage("秒杀商品不存在");
                return "fail";
            }
            
            // 3. 验证秒杀时间是否有效
            Date now = new Date();
            if (now.before(seckillGoods.getStartTime())) {
                setMessage("秒杀尚未开始");
                return "fail";
            }
            if (now.after(seckillGoods.getEndTime())) {
                setMessage("秒杀已经结束");
                return "fail";
            }
            
            // 4. 验证用户是否已经参与过该秒杀
            SeckillOrder existingOrder = seckillDAO.findSeckillOrderByUserIdAndSeckillId(user.getUserID(), seckillId);
            if (existingOrder != null) {
                setMessage("您已经参与过该秒杀");
                return "fail";
            }
            
            // 5. 扣减库存（这里需要后续结合Redis和Redisson实现分布式锁和库存预减）
            int result = seckillDAO.reduceSeckillStock(seckillId);
            if (result <= 0) {
                setMessage("商品已抢完");
                return "fail";
            }
            
            // 6. 创建秒杀订单
            SeckillOrder order = new SeckillOrder();
            order.setSeckillOrderId(Long.toString(System.currentTimeMillis()) + "_" + user.getUserID());
            order.setSeckillId(seckillId);
            order.setGoodsId(seckillGoods.getGoodsId());
            order.setUserId(user.getUserID());
            order.setSeckillPrice(seckillGoods.getSeckillPrice());
            order.setCreateTime(new Date());
            order.setStatus(0); // 待支付
            seckillDAO.createSeckillOrder(order);
            
            // 7. 后续需要结合RabbitMQ实现异步处理订单
            
            setMessage("秒杀成功，请尽快支付");
            return "success";
            
        } catch (DAOException e) {
            e.printStackTrace();
            setMessage("秒杀失败：" + e.getMessage());
            return "error";
        }
    }
}
