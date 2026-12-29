package com.jlu.entity;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.Map;

public class BuyDto {
    @NotNull(message = "非法请求：用户ID不能为空")
    private   Integer userId;
    @NotNull(message = "非法请求：购买信息不能为空")
    private Map<
            @NotNull(message = "非法请求：购买id")
            Integer,
            @NotNull(message = "非法请求：购买数量不能为空")
            @Min(value = 1, message = "非法请求：购买数量不能小于1")
            Integer> buyid_Num;

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public void setBuyid_Num(Map<Integer, Integer> buyid_Num) {
        this.buyid_Num = buyid_Num;
    }

    public Integer getUserId() {
        return userId;
    }

    public Map<Integer, Integer> getBuyid_Num() {
        return buyid_Num;
    }
}
