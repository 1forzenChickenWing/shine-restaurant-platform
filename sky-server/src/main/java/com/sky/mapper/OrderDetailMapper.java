package com.sky.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.sky.entity.OrderDetail;
import com.sky.entity.SalesTop10;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDate;
import java.util.List;

@Mapper
public interface OrderDetailMapper extends BaseMapper<OrderDetail> {
    void insertBatch(List<OrderDetail> list);

    @Select("select * from order_detail where order_id = #{id}")
    List<OrderDetail> queryByOrderId(Long id);

    @Delete("delete from order_detail where order_id = #{id}")
    void deleteByOrderId(Long id);

    @Select("select od.name,sum(od.number) num from order_detail od join orders o on od.order_id = o.id " +
            "where o.status = 5 and o.order_time >= #{begin} " +
            "and o.order_time < date_add(#{end},interval 1 day)" +
            "group by od.name order by num desc limit 0,10")
    List<SalesTop10> queryTop10(LocalDate begin, LocalDate end);
}
