package com.sky.task;

import com.sky.mapper.OrdersMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class OrderTask {

    @Autowired
    private OrdersMapper ordersMapper;

    //@Scheduled(cron = "0 * * * * ?")
    public void checkPayTimeOutOrders(){
        ordersMapper.checkPayTimeOutOrders();
    }

    //@Scheduled(cron = "0 0 1 * * ?")
    public void checkDeliveryTimeOutOrders(){
        ordersMapper.checkDeliveryTimeOutOrders();
    }
}
