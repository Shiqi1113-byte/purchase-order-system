package com.jlu.mapper;


import com.jlu.entity.Order;
import com.jlu.entity.OrderQueryDto;
import com.jlu.entity.OrderVO;
import org.apache.ibatis.annotations.*;

import java.util.List;

public interface OrderMapper {
    @Select("SELECT * FROM t_order where id=#{id}")
    @Results({
            @Result(property = "userId", column = "user_id"),
            @Result(property = "totalAmount", column = "total_amount"),
            @Result(property = "createTime", column = "create_time"),
            @Result(property = "orderDetailList", column = "id",
                    many = @Many(select = "com.jlu.mapper.OrderDetailMapper.selectByOrderId"))
    })
    OrderVO getOrderWithOrderDetail(Integer id);
    // 强制增加 Options 回写主键，将数据库生成的 id 注入到 order 对象的 id 属性中
    @Insert("INSERT INTO t_order(user_id, total_amount, create_time) VALUES(#{userId}, #{totalAmount}, #{createTime})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insertOrder(Order order);
    // 方法名必须与 XML 严格一致
    OrderVO getOrderWithOrderDetailLeftJoin(Integer id);
    // 接收 DTO 作为查询载体，返回聚合后的全量视图列表
    List<OrderVO> getHistoricalOrders(OrderQueryDto queryDto);

}
