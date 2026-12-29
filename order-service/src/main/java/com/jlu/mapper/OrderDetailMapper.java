package com.jlu.mapper;

import com.jlu.entity.OrderDetail;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface OrderDetailMapper {
    @Select("SELECT * FROM t_order_detail WHERE order_id = #{id}")
    public List<OrderDetail> selectByOrderId(Integer id);

    @Insert("INSERT INTO t_order_detail(id,order_id,buy_num,weapon_id) VALUES(#{id},#{orderId},#{buyNum},#{weaponId})")
    int insertOrderDetail(OrderDetail orderDetail);
    // 使用 @Param 注解显式声明集合在 XML 中的引用变量名为 "list"
    int batchInsert(@Param("list") List<OrderDetail> list);
}
