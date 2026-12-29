package com.jlu.service;


import com.fasterxml.jackson.databind.ObjectMapper;
import com.jlu.common.BusinessException;
import com.jlu.entity.Tank;
import com.jlu.entity.TankVO;
import com.jlu.mapper.TankMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;


import java.util.List;

@Service
public class TankService {
    private static final Logger log = LoggerFactory.getLogger(TankService.class);
    @Autowired
    private TankMapper tankMapper;
    @Autowired
    private StringRedisTemplate stringRedisTemplate;
    @Autowired
    private ObjectMapper objectMapper;
    @Transactional
    public void addTank(Tank tank) {
        log.info("====== 开启事务防护罩，正在执行添加... ======");
        List<Tank> list= tankMapper.selectAll();
        //boolean flag = true;
        for (Tank tank1 : list) {
            if (tank1.getModel().equals(tank.getModel())){
                throw new BusinessException(400,"添加失败，该型号的坦克已存在！");
            }
        }
        tankMapper.insertTank(tank);
        log.info("====== 添加完毕，准备关闭防护罩并提交数据... ======");
    }
    // 直接调用 Mapper 里的多表查询方法
    public TankVO getTankWithWeapons(Integer id) {
        return tankMapper.getTankWithWeaponsLeftJoin(id);
    }
    @Transactional
    public void updateTank(Tank tank) {
        // 1. 物理更新数据库（DML 进入 MySQL 缓冲区）
        tankMapper.updateTank(tank);

        // 2. 注册事务同步回调
        // 物理含义：告诉 Spring，只有当底层的 connection.commit() 成功返回 ACK 后，再执行后续代码
        if (TransactionSynchronizationManager.isActualTransactionActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    // 3. 此时事务已提交，MySQL 新值已对全量线程可见，执行删除是绝对安全的
                    String redisKey = "tank:detail:" + tank.getId();
                    stringRedisTemplate.delete(redisKey);
                    log.info("====== ⚡ 数据库事务已提交，Redis 缓存物理清除成功 ======");
                }
            });
        }
    }

}
