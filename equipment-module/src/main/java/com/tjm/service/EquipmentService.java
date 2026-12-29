package com.tjm.service;

import com.tjm.common.BusinessException;
import com.tjm.entity.Equipment;
import com.tjm.mapper.EquipmentMapper;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;



@Service
public class EquipmentService {
    private static final Logger logger = org.slf4j.LoggerFactory.getLogger(EquipmentService.class);
    @Autowired
    private EquipmentMapper equipmentMapper;

    @Transactional
    public void allocateEquipment(Equipment equip) {
        // 你的物理代码
        int rows = equipmentMapper.deductStockWithVersion(equip);
        if (rows == 0) {
            throw new BusinessException(500, "网络拥挤，装备已被抢占！");
        }
    }
    @Transactional
    public void allocateEquipment2(Equipment equip) {
        // 第一次尝试扣减
        int rows = equipmentMapper.deductStockWithVersion(equip);

        // 如果一次就成功了，直接物理阻断退出
        if (rows > 0) {
            return;
        }

        // 如果失败，开启自旋重试机制 (最多 3 次)
        int maxRetries = 3;
        for (int i = 0; i < maxRetries; i++) {
            // ⚡ 极其核心的一步：必须重新查库，拿到最新版本号（刷新你的内存情报）⚡
            Equipment freshEquip = equipmentMapper.selectById(equip.getId());

            // 既然重新查了，顺便做个底线防御：万一刚好库存被别人扣成 0 了，直接抛异常，不用试了
            if (freshEquip.getStock() <= 0) {
                throw new BusinessException(500, "手慢了，装备已被彻底抢空！");
            }

            // 拿着最新的版本号，再次发起碰撞
            rows = equipmentMapper.deductStockWithVersion(freshEquip);
            if (rows > 0) {
                logger.info("第 {} 次重试抢占成功！", i + 1);
                return; // ⚡ 成功则直接 return 阻断方法，绝对不要走到最后的 throw
            }
        }

        // 如果循环结束了依然没有 return 出去，说明 3 次碰撞全部失败
        throw new BusinessException(500, "当前网络极其拥挤，请稍后重新发起调拨请求！");
    }
}
