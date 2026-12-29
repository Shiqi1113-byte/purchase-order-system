package com.jlu.entity;

import org.springframework.stereotype.Component;

@Component // 【植入智能芯片：把控制权交给 Spring】
public class Engine {
    public Engine() {
        System.out.println("====== 底层工厂：嗡嗡嗡！正在为你组装一台 V12 涡轮增压发动机！======");
    }
    public void start() {
        System.out.println("引擎轰鸣！马力全开！");
    }
}
