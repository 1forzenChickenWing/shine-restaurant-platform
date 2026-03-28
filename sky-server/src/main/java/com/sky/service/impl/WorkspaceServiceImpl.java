package com.sky.service.impl;

import com.sky.constant.MessageConstant;
import com.sky.constant.StatusConstant;
import com.sky.entity.Dish;
import com.sky.entity.Orders;
import com.sky.entity.Setmeal;
import com.sky.entity.Turnover;
import com.sky.mapper.*;
import com.sky.service.WorkspaceService;
import com.sky.vo.BusinessDataVO;
import com.sky.vo.DishOverViewVO;
import com.sky.vo.OrderOverViewVO;
import com.sky.vo.SetmealOverViewVO;
import io.swagger.models.auth.In;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.AutoConfigureOrder;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class WorkspaceServiceImpl implements WorkspaceService {


    @Autowired
    private OrdersMapper ordersMapper;
    @Autowired
    private ReportMapper reportMapper;
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private DishMapper dishMapper;
    @Autowired
    private SetmealMapper setmealMapper;

    @Override
    public BusinessDataVO businessData(LocalDate begin,LocalDate end) {
        List<Turnover> turnovers = reportMapper.newQueryTurnoverByDate(begin,end);
        if(turnovers == null || turnovers.isEmpty())return BusinessDataVO.builder().turnover(0.0).unitPrice(0.0).validOrderCount(0).newUsers(0).build();
        Double turnover = turnovers.stream().mapToDouble((turnover1) -> turnover1.getTurnover().doubleValue()).sum();
        Map<String,Object> map = new HashMap<>();
        map.put("begin", LocalDateTime.of(begin, LocalTime.MIN));
        map.put("end",LocalDateTime.of(end,LocalTime.MAX));
        map.put("status",null);
        Integer totalCount = ordersMapper.newQueryByOrderTime(map);
        map.put("status", Orders.COMPLETED);
        Integer validCount = ordersMapper.newQueryByOrderTime(map);
        Double unitPrice = turnover/validCount;
        Double orderCompletionRate = validCount.doubleValue()/totalCount;
        map.put("end",end.plusDays(1));
        Integer newUser = userMapper.statistics(map).intValue();

        return BusinessDataVO.builder()
                .newUsers(newUser)
                .orderCompletionRate(orderCompletionRate)
                .unitPrice(unitPrice)
                .turnover(turnover)
                .validOrderCount(validCount)
                .build();
    }

    @Override
    public OrderOverViewVO overviewOrders() {
        LocalDate now = LocalDate.parse(LocalDate.now().toString(),DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        OrderOverViewVO orderOverViewVO = new OrderOverViewVO();
        Map<String,Object> map = new HashMap<>();

        map.put("begin",LocalDateTime.of(now,LocalTime.MIN));
        map.put("end",LocalDateTime.of(now,LocalTime.MAX));
        map.put("status",Orders.TO_BE_CONFIRMED);
        orderOverViewVO.setWaitingOrders(ordersMapper.newCountStatus(map));
        map.put("status",Orders.DELIVERY_IN_PROGRESS);
        orderOverViewVO.setDeliveredOrders(ordersMapper.newCountStatus(map));
        map.put("status",Orders.COMPLETED);
        orderOverViewVO.setCompletedOrders(ordersMapper.newCountStatus(map));
        map.put("status",Orders.CANCELLED);
        orderOverViewVO.setCancelledOrders(ordersMapper.newCountStatus(map));
        map.put("end",now.plusDays(1));
        map.put("status",null);
        orderOverViewVO.setAllOrders(ordersMapper.queryByOrderTime(map));

        return orderOverViewVO;
    }

    @Override
    public DishOverViewVO overviewDishes() {
        DishOverViewVO dishOverViewVO = new DishOverViewVO();
        List<Dish> list = dishMapper.list(Dish.builder().status(StatusConstant.ENABLE).build());
        if(list == null || list.isEmpty())dishOverViewVO.setSold(0);
        else dishOverViewVO.setSold(list.size());
        list = dishMapper.list(Dish.builder().status(StatusConstant.DISABLE).build());
        if(list == null || list.isEmpty())dishOverViewVO.setDiscontinued(0);
        else dishOverViewVO.setDiscontinued(list.size());
        return dishOverViewVO;
    }

    @Override
    public SetmealOverViewVO overviewSetmeals() {
        SetmealOverViewVO setmealOverViewVO = new SetmealOverViewVO();
        List<Setmeal> list = setmealMapper.queryByStatus(StatusConstant.ENABLE);
        if(list == null || list.isEmpty())setmealOverViewVO.setSold(0);
        else setmealOverViewVO.setSold(list.size());
        list = setmealMapper.queryByStatus(StatusConstant.DISABLE);
        if(list == null || list.isEmpty())setmealOverViewVO.setDiscontinued(0);
        else setmealOverViewVO.setDiscontinued(list.size());
        return setmealOverViewVO;
    }


}
