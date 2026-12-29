package com.jlu.common;
/**
 * 业务逻辑异常（专用于拦截：余额不足、库存不够、密码错误等预期内的失败）
 */
public class BusinessException extends RuntimeException {
    private Integer code;
    //400 Service Exception
    //100 login  Exception
    public BusinessException(String msg) {
        super(msg);
        this.code = 400; // 默认给个 400 (Bad Request) 代表是前端或用户的操作问题
    }

    public BusinessException(Integer code, String msg) {
        super(msg);
        this.code = code;
    }

    public Integer getCode() {
        return code;
    }

    public void setCode(Integer code) {
        this.code = code;
    }
}

