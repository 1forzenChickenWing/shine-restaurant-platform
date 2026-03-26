package com.sky.service.impl;
import com.sky.entity.Turnover;
import com.sky.mapper.ReportMapper;
import com.sky.service.ReportService;
import com.sky.vo.TurnoverReportVO;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;


@Service
public class ReportServiceImpl implements ReportService {

    @Autowired
    private ReportMapper reportMapper;

    @Override
    public TurnoverReportVO turnover(LocalDate begin, LocalDate end)throws Exception {
        if(begin == null || end == null)throw new Exception("日期为空");
        List<Turnover> list = reportMapper.queryTurnoverByDate(begin,end);
        TurnoverReportVO reportVO = new TurnoverReportVO();
        if(list == null || list.isEmpty())return reportVO;
        LocalDate temp = begin.minusDays(1);
        Set<LocalDate> set = new HashSet<>();
        list.forEach(turnover -> set.add(turnover.getDate()));
        while(!temp.equals(end)) {
            temp = temp.plusDays(1);
            if(!set.contains(temp))list.add(Turnover.builder().date(temp).turnover(new BigDecimal("0.0")).build());
        }
        list.sort(Comparator.comparing(Turnover::getDate));
//        StringJoiner dates = new StringJoiner(",");
//        StringJoiner turnovers = new StringJoiner(",");
//        for(Turnover turnover:list){
//            dates.add(turnover.getDate().toString());
//            turnovers.add(turnover.getTurnover().toString());
//        }
//        reportVO.setDateList(dates.toString());
//        reportVO.setTurnoverList(turnovers.toString());
//        LocalDateTime.of(date, LocalTime.MIN);
//        map.put();.....
//        mapper.method(map);
//        it can be done;
        reportVO.setDateList(StringUtils.join(list.stream()
                .map(Turnover::getDate).collect(Collectors.toList()), ","));
        reportVO.setTurnoverList(StringUtils.join(list.stream()
                .map(turnover -> turnover.getTurnover() == null ? 0.0 : turnover.getTurnover()).collect(Collectors.toList()),","));
        return reportVO;
    }
}
