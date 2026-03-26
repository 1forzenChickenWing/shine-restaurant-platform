package com.sky.service;

import com.sky.vo.OrderStatisticsVO;
import com.sky.vo.TurnoverReportVO;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public interface ReportService {
    TurnoverReportVO turnover(LocalDate begin, LocalDate end)throws Exception;
}
