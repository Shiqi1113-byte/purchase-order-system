package com.tjm.common;

public class BusinessException extends RuntimeException {

    // 只需要维护我们自定义的状态码，message 交给父类管理
    private Integer code = 500;

    // 构造器 1：全参
    public BusinessException(Integer code, String message) {
        super(message); // ⚡ 强制注入到父类的物理内存中
        this.code = code;
    }

    // 构造器 2：单 message
    public BusinessException(String message) {
        super(message);
    }

    public Integer getCode() {
        return code;
    }

    public void setCode(Integer code) {
        this.code = code;
    }

    // 绝对不需要重写 getMessage()！直接调用父类原生方法即可。
}