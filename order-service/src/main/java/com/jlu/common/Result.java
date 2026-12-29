package com.jlu.common;

// 【全军统一通讯协议】
public class Result<T> {

    private Integer code; // 状态码：比如 200 代表大捷，500 代表内部爆炸
    private String msg;   // 给前端看的提示信息
    private T data;       // 真正要传输的货物（比如张三的账户信息，用泛型 T 做到万物皆可装）

    // 构造方法
    public Result() {}
    public Result(Integer code, String msg, T data) {
        this.code = code;
        this.msg = msg;
        this.data = data;
    }

    // --- 极其好用的工厂方法，一键打包成功或失败的包裹 ---

    // 1. 打包成功，且带有货物
    public static <T> Result<T> success(T data) {
        return new Result<>(200, "操作成功", data);
    }

    // 2. 打包成功，但不需要带货物（比如转账成功，只要报个信）
    public static <T> Result<T> success() {
        return new Result<>(200, "操作成功", null);
    }

    // 3. 打包失败的报警包裹
    public static <T> Result<T> error(Integer code, String msg) {

        return new Result<>(code, msg, null);
    }

    // 注意：一定要给 code, msg, data 加上 Getter 和 Setter！
    // 否则底层的 JSON 翻译官（Jackson）会因为找不到属性而报错！
    public Integer getCode() { return code; }
    public void setCode(Integer code) { this.code = code; }
    public String getMsg() { return msg; }
    public void setMsg(String msg) { this.msg = msg; }
    public T getData() { return data; }
    public void setData(T data) { this.data = data; }
}