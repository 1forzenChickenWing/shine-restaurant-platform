package com.sky.mapper;

import com.github.pagehelper.Page;
import com.sky.dto.OrdersPageQueryDTO;
import com.sky.entity.Orders;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface OrdersMapper {

    void insert(Orders orders);

    @Select("select * from orders where id = #{id}")
    Orders queryById(Long id);

    List<Orders> select(Orders orders);

    Page<Orders> selectByPage(OrdersPageQueryDTO ordersPageQueryDTO);

    void update(Orders orders);

    @Select("select count(0) from orders where status = #{status}")
    Integer countStatus(Integer status);

    @Update("update orders set status = 6,cancel_reason = '订单支付超时',cancel_time = now()" +
            "where Date_add(order_time,interval 15 minute) < now() and status = 1")
    void checkPayTimeOutOrders();

    @Update("update orders set status = 5 where status = 4 and " +
            "now() > estimated_delivery_time ")
    void checkDeliveryTimeOutOrders();
}
