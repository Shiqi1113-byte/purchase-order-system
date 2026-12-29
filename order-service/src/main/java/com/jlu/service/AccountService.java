package com.jlu.service;

import com.jlu.common.BusinessException;
import com.jlu.entity.Account;
import com.jlu.entity.BuyDto;
import com.jlu.mapper.AccountMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
// 【注意】：一定要导入这两个 slf4j 的包！
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.math.BigDecimal;

@Service
public class AccountService {

    // 【极其核心的动作】：在这个类里，装载专属的军用雷达探头！
    // 告诉雷达，当前监控的阵地是 AccountService.class
    private static final Logger log = LoggerFactory.getLogger(AccountService.class);

    @Autowired
    private AccountMapper accountMapper;

    @Transactional
    public void transferMoney(Integer fromId, Integer toId, BigDecimal amount) {

        log.info("====== 开启事务防护罩，正在执行转账... ======");

        Account fromAccount = accountMapper.selectById(fromId);
        Account toAccount = accountMapper.selectById(toId);

        // 【新增的绝对防线：业务熔断】
        // 在金融系统中，BigDecimal 比大小不能用 < 或 >，必须用 compareTo()
        // 如果 fromAccount 的余额 < amount，compareTo 会返回 -1
        if (fromAccount.getBalance().compareTo(amount) < 0) {
            log.error("拦截到非法操作：账户 [{}] 余额不足！当前余额：{}，试图转账：{}",
                    fromId, fromAccount.getBalance(), amount);

            // 【主动引爆！】
            // 抛出一个运行时异常。这一步极其关键：
            // 1. 瞬间切断后续的代码执行（钱不会再扣了）。
            // 2. 瞬间触发 @Transactional 的回滚机制。
            // 3. 瞬间被你写的 @RestControllerAdvice 防空塔精准捕获！
            throw new BusinessException(400,"账户余额不足，转账强行终止！");
        }

        // ... 下面的扣钱、加钱落盘逻辑保持不变 ...
        fromAccount.setBalance(fromAccount.getBalance().subtract(amount));
        toAccount.setBalance(toAccount.getBalance().add(amount));
        // 【黑魔法：占位符输出】
        // 在专业日志里，千万不要用 + 号去拼接字符串，极度消耗内存！
        // 用大括号 {} 当占位符，日志引擎会在底层极其高效地把数据填进去！
        log.info("后厨执行扣款：账户 ID [{}], 扣除金额 [{}]", fromId, amount);
        accountMapper.updateAccount(fromAccount);

        log.info("后厨执行入账：账户 ID [{}], 增加金额 [{}]", toId, amount);
        accountMapper.updateAccount(toAccount);

        log.info("====== 转账逻辑执行完毕，准备关闭防护罩并提交数据... ======");
    }
    @Transactional
    public void buyAmmo(BuyDto buyDto){
        log.info("====== 购买弹药... ======");
        Integer accountId = buyDto.getUserId();
        BigDecimal cost = null;
        cost.valueOf(500);
        Account account = accountMapper.selectById(accountId);
        if (account==null) throw new BusinessException(400,"账户不存在");
        if (account.getBalance().compareTo(cost)<0) throw new BusinessException(400,"账户余额不足");
        // 把算好的新余额，直接塞回原有的老账户肚子里
        account.setBalance(account.getBalance().subtract(cost));
        accountMapper.updateAccount(account);
        log.info("购买成功service");
    }
}