package com.jlu.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class OrderVO {
    private Integer id;
    private Integer userId;
    private BigDecimal totalAmount;
    private LocalDateTime createTime;
    private List<OrderDetail> orderDetailList;

    @Override
    public String toString() {
        return "OrderVO{" +
                ", userId=" + userId +
                ", totalamoubt=" + totalAmount +
                ", createTime=" + createTime +
                ", orderDetailList=" + orderDetailList +
                '}';
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getId() {
        return id;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }

    public void setOrderDetailList(List<OrderDetail> orderDetailList) {
        this.orderDetailList = orderDetailList;
    }


    public Integer getUserId() {
        return userId;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public List<OrderDetail> getOrderDetailList() {
        return orderDetailList;
    }
}
