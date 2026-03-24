package com.sky.mapper;

import com.github.pagehelper.Page;
import com.sky.entity.Orders;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface OrdersMapper {

    void insert(Orders orders);

    @Select("select * from orders where id = #{id}")
    Orders queryById(Long id);

    List<Orders> select(Orders orders);

    Page<Orders> selectByPage(Orders orders);
}
