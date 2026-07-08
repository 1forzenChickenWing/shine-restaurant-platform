package com.sky.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.sky.entity.Turnover;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface ReportMapper {

    @Select("select date(order_time) date,sum(amount) turnover from orders " +
            "where status = 5 and date(order_time) between #{begin} and date_add(#{end},interval" +
            " 1 day) group by date(order_time)")
    List<Turnover> queryTurnoverByDate(LocalDate begin, LocalDate end);
    @Select("select date(order_time) date,sum(amount) turnover from orders " +
            "where status = 5 and order_time >= #{begin} and order_time < date_add(#{end},interval" +
            " 1 day) group by date(order_time)")
    List<Turnover> newQueryTurnoverByDate(LocalDate begin, LocalDate end);
}
