package com.sky.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sky.vo.*;

import java.time.LocalDate;

public interface WorkspaceService {
    BusinessDataVO businessData(LocalDate begin,LocalDate end);

    OrderOverViewVO overviewOrders();

    DishOverViewVO overviewDishes();

    SetmealOverViewVO overviewSetmeals();
}
