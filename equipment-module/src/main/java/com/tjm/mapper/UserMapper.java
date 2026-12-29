package com.tjm.mapper;

import com.tjm.entity.OrderQueryDto;
import com.tjm.entity.UserVO;

import java.util.List;

public interface UserMapper {
List<UserVO> getUserTotalOrderById(OrderQueryDto queryDto);
}
