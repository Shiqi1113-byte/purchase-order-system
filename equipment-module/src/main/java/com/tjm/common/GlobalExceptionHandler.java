package com.tjm.common;

import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(BusinessException.class)
    public Result<String> handleBusinessException(BusinessException e) {
        return Result.error(e.getCode(), e.getMessage());
    }
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Result<String> handleValidationException(MethodArgumentNotValidException e) {
        String message=e.getBindingResult().getFieldError().getDefaultMessage();
        return Result.error(400, "参数校验失败：" + message);
    }
    @ExceptionHandler(Exception.class)
    public Result<String> handleException(Exception e) {
        String message = e.getMessage();
        return Result.error(500, "发生未知异常:"+ message);
    }
}
