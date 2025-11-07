package com.lrmz.entity;

import java.util.Date;

/**
 * 秒杀商品实体类
 */
public class SeckillGoods {
    private int seckillId;
    private int goodsId;
    private int seckillNum;
    private double seckillPrice;
    private Date startTime;
    private Date endTime;
    private int status;
    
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
    public int getSeckillNum() {
        return seckillNum;
    }
    public void setSeckillNum(int seckillNum) {
        this.seckillNum = seckillNum;
    }
    public double getSeckillPrice() {
        return seckillPrice;
    }
    public void setSeckillPrice(double seckillPrice) {
        this.seckillPrice = seckillPrice;
    }
    public Date getStartTime() {
        return startTime;
    }
    public void setStartTime(Date startTime) {
        this.startTime = startTime;
    }
    public Date getEndTime() {
        return endTime;
    }
    public void setEndTime(Date endTime) {
        this.endTime = endTime;
    }
    public int getStatus() {
        return status;
    }
    public void setStatus(int status) {
        this.status = status;
    }
}
