package com.jlu.entity;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

import java.math.BigDecimal;

public class OrderQueryDto {
    private Integer userId;
    @DecimalMin(value = "0.00", message = "查询金额不能为负数")
    private BigDecimal minAmount;
    @Min(value = 1, message = "页码必须从 1 开始")
    private Integer pageNum=1;
    @Max(value = 100, message = "页大小不能超过 100")
    private Integer pageSize=10;

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public void setPageNum(Integer pageNum) {
        this.pageNum = pageNum;
    }

    public void setPageSize(Integer pageSize) {
        this.pageSize = pageSize;
    }

    public Integer getPageNum() {
        return pageNum;
    }

    public Integer getPageSize() {
        return pageSize;
    }

    public void setMinAmount(BigDecimal minAmount) {
        this.minAmount = minAmount;
    }

    public Integer getUserId() {
        return userId;
    }

    public BigDecimal getMinAmount() {
        return minAmount;
    }
}
