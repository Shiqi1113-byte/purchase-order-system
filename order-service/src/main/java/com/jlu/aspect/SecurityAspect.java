package com.jlu.aspect;

import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.stereotype.Component;

@Component // 先把它交给 Spring 管理
@Aspect    // 【黑魔法标志】：告诉 Spring，我不是一个普通类，我是一张拦截网！
public class SecurityAspect {

    // @Before 代表我要在目标方法【执行之前】进行拦截
    //    // 括号里的是“切入点表达式”，这句咒语的意思是：
    //    // 拦截 com.jlu.service 包下，所有类的所有方法 (..)代表无视参数
    @Before("execution(* com.jlu.service.*.*(..))")
    public void checkSecurity() {
        System.out.println("[高维雷达拦截]：警告！检测到核心业务即将执行，正在进行安全校验...");
    }
}