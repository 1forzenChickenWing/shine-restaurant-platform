package com.sky.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.sky.ano.AutoFill;
import com.sky.entity.User;
import com.sky.enumeration.OperationType;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.Map;

@Mapper
public interface UserMapper extends BaseMapper<User> {
    @Select("select * from user where openid = #{openId}")
    User queryByOpenId(String openId);
    //@AutoFill(OperationType.INSERT)
//    void insert(User user);

    @Select("select * from user where id = #{id}")
    User queryById(Long id);

    Long statistics(Map<String, Object> map);
}
