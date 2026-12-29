package com.jlu.common;

import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {
    // ⚡ 【V3.0 新增：恶意参数/非法请求高精度拦截】
    @ExceptionHandler(org.springframework.web.bind.MethodArgumentNotValidException.class)
    public Result<String> handleValidationException(org.springframework.web.bind.MethodArgumentNotValidException e) {
        // 从 AOP 代理的尸体中，精确提取出引发爆炸的字段和我们在 DTO 里写的 message
        String errorMsg = e.getBindingResult().getFieldError().getDefaultMessage();

        // 400 状态码明确告知前端：你的 JSON 参数格式不对，被服务器防线击落了
        return Result.error(400, "参数校验失败：" + errorMsg);
    }

    // ⚡ 【V2.0 新增：高精度拦截导弹】
    // 专门拦截你在代码里手动 throw new BusinessException("...") 的预期内错误
    @ExceptionHandler(BusinessException.class)
    public Result<String> handleBusinessException(BusinessException e) {
        // 这是预料之中的业务阻断（如余额不足、密码错误），不需要在后台打印恐怖的红色堆栈报警
        // 直接提取精确的业务错误码和信息，优雅地递给前端
        return Result.error(e.getCode(), "业务拦截：" + e.getMessage());
    }


    // 🛡️ 【V1.0 保留：全量兜底防空网】 (也就是你刚才发我的代码)
    // 拦截所有漏网之鱼，即非预期的致命系统崩溃（如 NullPointerException、数据库断连）
    @ExceptionHandler(Exception.class)
    public Result<String> handleException(Exception e) {
        // 这种是真正的系统灾难，必须在后台控制台打印出真实的红字报警，留给自己排查用
        System.out.println("====== 致命警报！系统发生未知崩溃：" + e.getMessage() + " ======");
        e.printStackTrace();

        // 极其优雅地把爆炸碎片装进标准餐盒里，但不再把详细的底层堆栈暴露给用户
        return Result.error(500, "指挥官，系统内部发生未知异常，请联系工程师排查！");
    }
}