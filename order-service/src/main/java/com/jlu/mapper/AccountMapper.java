package com.jlu.mapper;

import com.jlu.entity.Account;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

// 这只是一个接口！里面连具体的实现代码都没有！全靠 Spring 动态代理(假货)自动生成！
public interface AccountMapper {

    // 极其暴力的注解 SQL：直接去靶场里把所有账户查出来！
    @Select("SELECT * FROM t_account")
    List<Account> selectAll();
    // 【后厨新增图纸】：根据狙击目标的 ID 查单人
    @Select("SELECT * FROM t_account WHERE id = #{id}")
    Account selectById(Integer id);
    // 【后厨新增】：把一个完整的对象塞进数据库！
    // 极其暴力的注解 SQL：向 t_account 表里插入 name 和 balance
    @Insert("INSERT INTO t_account(name, balance) VALUES(#{name}, #{balance})")
    int insertAccount(Account account);
    // 【后厨新增】：更新账户的余额数据
    @Update("UPDATE t_account SET balance = #{balance} WHERE id = #{id}")
    int updateAccount(Account account);
}