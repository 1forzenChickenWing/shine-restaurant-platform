package com.sky.mapper;

import com.sky.entity.Turnover;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface ReportMapper {

    @Select("select date(order_time) date,sum(amount) turnover from orders " +
            "where status = 5 and date(order_time) between date_sub(curdate(),interval 7 day) and date_sub(curdate(),interval" +
            " 1 day) group by date(order_time)")
    List<Turnover> queryTurnoverByDate(LocalDate begin, LocalDate end);
}
