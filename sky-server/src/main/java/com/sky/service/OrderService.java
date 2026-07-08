package com.sky.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sky.dto.OrdersPageQueryDTO;
import com.sky.dto.OrdersPaymentDTO;
import com.sky.dto.OrdersSubmitDTO;
import com.sky.entity.Orders;
import com.sky.result.PageResult;
import com.sky.result.Result;
import com.sky.vo.OrderPaymentVO;
import com.sky.vo.OrderStatisticsVO;
import com.sky.vo.OrderSubmitVO;
import com.sky.vo.OrderVO;

public interface OrderService extends IService<Orders> {
    OrderSubmitVO submit(OrdersSubmitDTO ordersSubmitDTO);

    OrderVO queryOrders(Long id);

    PageResult pageQuery(OrdersPageQueryDTO ordersPageQueryDTO);

    void cancel(Long id);

    OrderPaymentVO payment(OrdersPaymentDTO ordersPaymentDTO) throws Exception;

    void paySuccess(String outTradeNo) throws Exception;

    void oneMore(Long id);

    OrderStatisticsVO queryCountByOrdersStatus();

    void confirm(Long id,Integer status);

    void cancel(Long id, Integer cancelled, String rejectionReason) throws Exception;

    void reminder(Long id) throws Exception;
}
