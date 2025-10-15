package com.seckill.mapper;

import com.seckill.entity.User;
import org.apache.ibatis.annotations.Param;
import java.util.List;

public interface UserMapper {
    // 插入用户
    int insert(User user);
    
    // 根据ID删除用户
    int deleteById(@Param("id") Long id);
    
    // 更新用户信息
    int update(User user);
    
    // 根据ID查询用户
    User selectById(@Param("id") Long id);
    
    // 根据手机号码查询用户
    User selectByMobile(@Param("mobile") String mobile);
    
    // 查询所有用户
    List<User> selectList();
}