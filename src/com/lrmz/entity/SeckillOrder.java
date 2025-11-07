package com.lrmz.entity;

import java.util.Date;

/**
 * 秒杀订单实体类
 */
public class SeckillOrder {
    private String seckillOrderId;
    private int seckillId;
    private int goodsId;
    private int userId;
    private double seckillPrice;
    private Date createTime;
    private int status;
    
    public String getSeckillOrderId() {
        return seckillOrderId;
    }
    public void setSeckillOrderId(String seckillOrderId) {
        this.seckillOrderId = seckillOrderId;
    }
    public int getSeckillId() {
        return seckillId;
    }
    public void setSeckillId(int seckillId) {
        this.seckillId = seckillId;
    }
    public int getGoodsId() {
        return goodsId;
    }
    public void setGoodsId(int goodsId) {
        this.goodsId = goodsId;
    }
    public int getUserId() {
        return userId;
    }
    public void setUserId(int userId) {
        this.userId = userId;
    }
    public double getSeckillPrice() {
        return seckillPrice;
    }
    public void setSeckillPrice(double seckillPrice) {
        this.seckillPrice = seckillPrice;
    }
    public Date getCreateTime() {
        return createTime;
    }
    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }
    public int getStatus() {
        return status;
    }
    public void setStatus(int status) {
        this.status = status;
    }
}
