package com.tjm.entity;

import java.math.BigDecimal;

public class OrderQueryDto {
    private Integer userId;
    private Integer minAmount;     // 严格使用包装类 Integer
    private Integer pageNum;
    private Integer pageSize;

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public void setMinAmount(Integer minAmount) {
        this.minAmount = minAmount;
    }

    public void setPageNum(Integer pageNum) {
        this.pageNum = pageNum;
    }

    public void setPageSize(Integer pageSize) {
        this.pageSize = pageSize;
    }

    public Integer getUserId() {
        return userId;
    }

    public Integer getMinAmount() {
        return minAmount;
    }

    public Integer getPageNum() {
        return pageNum;
    }

    public Integer getPageSize() {
        return pageSize;
    }
}
