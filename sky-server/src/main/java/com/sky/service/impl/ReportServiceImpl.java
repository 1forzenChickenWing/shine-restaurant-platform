package com.sky.service.impl;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sky.dto.GoodsSalesDTO;
import com.sky.entity.AddressBook;
import com.sky.entity.Orders;
import com.sky.entity.SalesTop10;
import com.sky.entity.Turnover;
import com.sky.mapper.*;
import com.sky.service.ReportService;
import com.sky.service.WorkspaceService;
import com.sky.vo.*;
import org.apache.commons.lang.StringUtils;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;


@Service
public class ReportServiceImpl implements ReportService {

    @Autowired
    private ReportMapper reportMapper;
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private OrdersMapper ordersMapper;
    @Autowired
    private OrderDetailMapper orderDetailMapper;
    @Autowired
    private WorkspaceService workspaceService;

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

    @Override
    public UserReportVO user(LocalDate begin, LocalDate end) {
        // 创建日期集合对象，填充中间日期
        List<LocalDate> dateList = new ArrayList<>();
        List<Long> newUserList = new ArrayList<>();
        List<Long> totalUserList = new ArrayList<>();
        dateList.add(begin);
        while(!begin.equals(end)){
            dateList.add(begin = begin.plusDays(1));
        }
        // 遍历日期集合，为每日创建时间，从0~23点59，检查该时间区间内注册用户，并检查小于当日的注册时间的用户，分别放入各自列表
        for(LocalDate date :dateList){
            Map<String,Object> map = new HashMap<>();
            LocalDateTime endTime = LocalDateTime.of(date,LocalTime.MAX);
            map.put("end",endTime);
            totalUserList.add(userMapper.statistics(map));
            LocalDateTime beginTime = LocalDateTime.of(date,LocalTime.MIN);
            map.put("begin",beginTime);
            newUserList.add(userMapper.statistics(map));
        }
        // 用StringUtils封装vo返回
        return UserReportVO.builder()
                .dateList(StringUtils.join(dateList,","))
                .newUserList(StringUtils.join(newUserList,","))
                .totalUserList(StringUtils.join(totalUserList,","))
                .build();
    }

    @Override
    public OrderReportVO orders(LocalDate begin, LocalDate end) {
        List<LocalDate> dateList = new ArrayList<>();
        dateList.add(begin);
        while(!begin.equals(end)){
            begin = begin.plusDays(1);
            dateList.add(begin);
        }
        List<Integer> totalOrdersList = new ArrayList<>();
        List<Integer> validOrdersList = new ArrayList<>();
        for(LocalDate date:dateList){
            LocalDateTime beginTime = LocalDateTime.of(date,LocalTime.MIN);
            LocalDateTime endTime = LocalDateTime.of(date,LocalTime.MAX);
            Map<String,Object> map = new HashMap<>();
            map.put("begin",beginTime);
            map.put("end",endTime);
            map.put("status",null);
            Integer totalOrders = ordersMapper.queryByOrderTime(map);
            map.put("status", Orders.COMPLETED);
            Integer validOrders = ordersMapper.queryByOrderTime(map);
            totalOrdersList.add(totalOrders);
            validOrdersList.add(validOrders);
        }
        Integer totalOrderCount = totalOrdersList.stream().reduce(Integer::sum).get();
        Integer validOrderCount = validOrdersList.stream().reduce(Integer::sum).get();
        Double orderCompletionRate = 0.0;
        if(totalOrderCount != 0) orderCompletionRate = validOrderCount.doubleValue()/totalOrderCount;

        return OrderReportVO.builder()
                .orderCompletionRate(orderCompletionRate)
                .totalOrderCount(totalOrderCount)
                .validOrderCount(validOrderCount)
                .validOrderCountList(StringUtils.join(validOrdersList,","))
                .orderCountList(StringUtils.join(totalOrdersList,","))
                .dateList(StringUtils.join(dateList,","))
                .build();


    }

    @Override
    public SalesTop10ReportVO top10(LocalDate begin, LocalDate end) {
        List<String> nameList = new ArrayList<>();
        List<Integer> numberList = new ArrayList<>();

        List<SalesTop10> salesList = orderDetailMapper.queryTop10(begin,end);

        salesList.forEach(dish -> {
            nameList.add(dish.getName());
            numberList.add(dish.getNum());
        });

        return SalesTop10ReportVO.builder()
                .nameList(StringUtils.join(nameList,","))
                .numberList(StringUtils.join(numberList,","))
                .build();

    }

    @Override
    public HttpServletResponse export(HttpServletResponse response) throws Exception {

        LocalDate begin = LocalDate.now().minusDays(30);
        LocalDate end = LocalDate.now().minusDays(1);

        BusinessDataVO businessDataVO = workspaceService.businessData(begin,end);

        try {
            InputStream resourceAsStream = this.getClass().getClassLoader().getResourceAsStream("template/template1.xlsx");
            XSSFWorkbook excel = new XSSFWorkbook(resourceAsStream);
            XSSFSheet sheet = excel.getSheetAt(0);
            XSSFRow row = sheet.getRow(1);
            row.getCell(1).setCellValue("时间："+begin+"-"+end);
            row = sheet.getRow(3);
            row.getCell(2).setCellValue(businessDataVO.getTurnover());
            row.getCell(4).setCellValue(businessDataVO.getOrderCompletionRate());
            row.getCell(6).setCellValue(businessDataVO.getNewUsers());
            row = sheet.getRow(4);
            row.getCell(2).setCellValue(businessDataVO.getValidOrderCount());
            row.getCell(4).setCellValue(businessDataVO.getUnitPrice());
            LocalDate local = LocalDate.now().minusDays(30);
            for (int i = 0; i <30 ; i++) {
                LocalDate time = local.plusDays(i);
                row = sheet.getRow(7+i);
                businessDataVO = workspaceService.businessData(time,time);
                if(businessDataVO == null)break;
                row.getCell(1).setCellValue(time.toString());
                row.getCell(2).setCellValue(businessDataVO.getTurnover() == null ? 0.0 : businessDataVO.getTurnover());
                row.getCell(3).setCellValue(businessDataVO.getValidOrderCount() == null ?  0 : businessDataVO.getValidOrderCount());
                row.getCell(4).setCellValue(businessDataVO.getOrderCompletionRate() == null ?  0.0 : businessDataVO.getOrderCompletionRate());
                row.getCell(5).setCellValue(businessDataVO.getUnitPrice() == null ? 0.0 : businessDataVO.getUnitPrice());
                row.getCell(6).setCellValue(businessDataVO.getNewUsers() == null ? 0 : businessDataVO.getNewUsers());
            }
            ServletOutputStream outputStream = response.getOutputStream();
            excel.write(outputStream);
            excel.close();
            outputStream.close();

        } catch (Exception e) {
            e.printStackTrace();
        }
        return response;
    }
}
