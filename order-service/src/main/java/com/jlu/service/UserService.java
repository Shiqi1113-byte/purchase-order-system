package com.jlu.service;

import com.jlu.common.BusinessException;
import com.jlu.entity.User;
import com.jlu.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {
    //数据库里查出来的密码进行比对
    @Autowired
    private UserMapper userMapper;
    @Transactional
    public User login(String username, String password) {
        User user = userMapper.selectByUsername(username);
        if (user == null||!user.getPassword().equals(password)) throw new BusinessException(100,"账户或密码错误");
         return user;
    }

}
