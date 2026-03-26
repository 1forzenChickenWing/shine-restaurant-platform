package com.sky.controller.admin;

import com.sky.result.Result;
import com.sky.service.ReportService;
import com.sky.vo.TurnoverReportVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Slf4j
@RequestMapping("/admin/report")
@RestController
@Api(tags = "数据统计接口")
public class ReportController {

    @Autowired
    private ReportService reportService;

    @GetMapping("/turnoverStatistics")
    @ApiOperation("营业额统计接口")
    public Result turnover(@DateTimeFormat(pattern = "yyyy-MM-dd")LocalDate begin,
                           @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate end) throws Exception {
//        LocalDate start = LocalDate.parse(begin,DateTimeFormatter.ofPattern("yyyy-MM-dd"));
//        LocalDate end1 = LocalDate.parse(end,DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        TurnoverReportVO turnover = reportService.turnover(begin, end);
        return Result.success(turnover);
    }

}
