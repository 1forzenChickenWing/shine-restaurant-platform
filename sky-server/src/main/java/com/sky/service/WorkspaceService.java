package com.sky.service;

import com.sky.vo.*;

public interface WorkspaceService {
    BusinessDataVO businessData();

    OrderOverViewVO overviewOrders();

    DishOverViewVO overviewDishes();

    SetmealOverViewVO overviewSetmeals();
}
