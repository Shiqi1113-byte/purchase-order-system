package com.jlu.service;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.jlu.common.BusinessException;
import com.jlu.entity.*;
import com.jlu.mapper.AccountMapper;
import com.jlu.mapper.OrderDetailMapper;
import com.jlu.mapper.OrderMapper;
import com.jlu.mapper.WeaponMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class OrderService {

    @Autowired
    private OrderMapper orderMapper;
    @Autowired
    private OrderDetailMapper orderDetailMapper;
    @Autowired
    private AccountMapper accountMapper;
    @Autowired
    private WeaponMapper weaponMapper; // 必须依赖 WeaponMapper 查真实价格

    private static final Logger log = LoggerFactory.getLogger(OrderService.class);

    @Transactional
    public OrderVO buyAmmo(BuyDto buyDto) {
        Integer userId = buyDto.getUserId();
        Account account = accountMapper.selectById(userId);
        Map<Integer, Integer> items = buyDto.getBuyid_Num();
        BigDecimal totalCost = BigDecimal.ZERO;
        // 声明集合，用于在内存中暂存预组装的明细对象
        List<OrderDetail> detailList = new ArrayList<>();
        // 阶段一：单次网络查询与内存数据聚合
        for (Map.Entry<Integer, Integer> entry : items.entrySet()) {
            Integer weaponId = entry.getKey();
            Integer buyNum = entry.getValue();
            // 发起查询获取真实价格
            Weapon weapon = weaponMapper.selectById(weaponId);
            BigDecimal itemCost = weapon.getPrice().multiply(new BigDecimal(buyNum));
            totalCost = totalCost.add(itemCost);
            // 预构建实体对象存入内存集合，此时 orderId 暂缺 (null)
            OrderDetail detail = new OrderDetail();
            detail.setWeaponId(weaponId);
            detail.setBuyNum(buyNum);
            detailList.add(detail);
        }

        // 阶段二：校验与扣款
        if (account.getBalance().compareTo(totalCost) < 0) {
            throw new BusinessException(400,"账户余额不足");
        }
        account.setBalance(account.getBalance().subtract(totalCost));

        // 阶段三：核心数据链路写入
        Order order = new Order();
        order.setUserId(userId);
        order.setTotalAmount(totalCost);
        order.setCreateTime(LocalDateTime.now());
        // 执行插入并触发 MyBatis 将自增 ID 回写至 order.getId()
        orderMapper.insertOrder(order);

        // 阶段四：利用回写的 ID 补全内存集合数据，并触发批量 I/O
        for (OrderDetail detail : detailList) {
            detail.setOrderId(order.getId());
        }
        // 调用 XML 中的 batchInsert，单次网络请求完成全部明细写入
        orderDetailMapper.batchInsert(detailList);
        // 更新账户并返回聚合视图
        accountMapper.updateAccount(account);
        return orderMapper.getOrderWithOrderDetailLeftJoin(order.getId());
    }
    @Transactional
    public PageInfo<OrderVO> searchOrdersByPage(OrderQueryDto queryDto) {
        PageHelper.startPage(queryDto.getPageNum(), queryDto.getPageSize());
        List<OrderVO> list = orderMapper.getHistoricalOrders(queryDto);
        return new PageInfo<>(list);
    }
}