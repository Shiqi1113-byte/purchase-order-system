package com.jlu.mapper;

import com.jlu.entity.User;
import org.apache.ibatis.annotations.Select;

public interface UserMapper {
    @Select("select * from t_user where username =#{username}")
    public User selectByUsername(String username);
}
