package com.tjm.service;

import com.tjm.entity.OrderQueryDto;
import com.tjm.entity.UserVO;
import com.tjm.mapper.UserMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UserService {
    private static final Logger log = LoggerFactory.getLogger(UserService.class);
    @Autowired
    private UserMapper userMapper;
    @Transactional
    public List<UserVO> getUserOrders(OrderQueryDto queryDto) {
        log.info("开始查询用户订单");

        com.github.pagehelper.PageHelper.startPage(queryDto.getPageNum(), queryDto.getPageSize());


        return userMapper.getUserTotalOrderById(queryDto);
    }
}
