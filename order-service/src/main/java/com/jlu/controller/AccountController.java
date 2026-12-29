package com.jlu.controller;

import com.jlu.common.Result;
import com.jlu.entity.Account;
import com.jlu.entity.BuyDto;
import com.jlu.mapper.AccountMapper;
import com.jlu.service.AccountService;
import io.swagger.v3.oas.annotations.Operation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;

// 【网络雷达标签】：告诉 Spring Boot，这个类专门用来接收浏览器的 HTTP 请求！
@RestController
public class AccountController {

    // 【前台专属雷达】：注意这里的 class 名字变成了 AccountController.class！
    private static final Logger log = LoggerFactory.getLogger(AccountController.class);
    // 从 Spring 仓库里，把昨天造好的 MyBatis 主炮调出来！
    @Autowired
    private AccountMapper accountMapper;
    @Autowired
    private AccountService accountService;

    // 【映射标签】：规定浏览器的访问网址。
    // 意思是：只要浏览器访问 http://localhost:8080/fire，就立刻执行下面这个方法！
    @GetMapping("/fire")
    public Result<List<Account>> fire() {
        // 【换装】
        log.info("====== 接收到浏览器全军出击指令，准备查询全表... ======");
        List<Account> list = accountMapper.selectAll();
        return Result.success(list);
    }

    @GetMapping("/get")
    public Result<Account> getById(Integer id) {
        // 【换装】：用 {} 接收 id
        log.info("====== 接收到精准狙击指令，目标 ID：[{}] ======", id);
        Account account = accountMapper.selectById(id);
        return Result.success(account);
    }

    @PostMapping("/add")
    public Result<String> add(@RequestBody Account account) {
        // 【换装】：用 {} 接收名字
        log.info("====== 接收到空投物资，准备录入新兵：[{}] ======", account.getName());
        accountMapper.insertAccount(account);
        return Result.success("新兵 " + account.getName() + " 注册成功，基地已录入！");
    }

    @PostMapping("/transfer")
    public Result<String> transfer(Integer fromId, Integer toId, BigDecimal amount) {
        // 【换装】：用三个 {} 接收参数，极其清晰！
        log.info("====== 接收到转账指令：从 [{}] 转给 [{}]，金额：[{}] ======", fromId, toId, amount);
        accountService.transferMoney(fromId, toId, amount);
        return Result.success("转账成功");
    }
    @PostMapping("/account/buyAmmo")
    @Operation(summary = "购买穿甲弹")
    public Result<String> buyAmmo(@RequestBody BuyDto buyTo){
        accountService.buyAmmo(buyTo);
        return Result.success("购买成功");
    }
}