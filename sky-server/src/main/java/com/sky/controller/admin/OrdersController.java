package com.sky.controller.admin;


import com.sky.constant.MessageConstant;
import com.sky.dto.*;
import com.sky.entity.Orders;
import com.sky.mapper.OrdersMapper;
import com.sky.result.PageResult;
import com.sky.result.Result;
import com.sky.service.OrderService;
import com.sky.vo.OrderStatisticsVO;
import com.sky.vo.OrderVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RequestMapping("/admin/order")
@RestController
@Api(tags = "管理端订单接口")
public class OrdersController {

    @Autowired
    private OrderService orderService;

    @GetMapping("/conditionSearch")
    @ApiOperation("订单搜索")
    public Result ordersSearch(OrdersPageQueryDTO ordersPageQueryDTO){
        PageResult pageResult = orderService.pageQuery(ordersPageQueryDTO);
        return Result.success(pageResult);
    }

    @GetMapping("/details/{id}")
    @ApiOperation("查询订单详情")
    public Result queryByid(@PathVariable Long id){
        OrderVO orderVO = orderService.queryOrders(id);
        return  Result.success(orderVO);
    }

    @GetMapping("/statistics")
    @ApiOperation("查询各状态订单数量")
    public Result queryCountByOrdersStatus(){
        OrderStatisticsVO orderStatisticsVO =  orderService.queryCountByOrdersStatus();
        return Result.success(orderStatisticsVO);
    }

    @PutMapping("/rejection")
    @ApiOperation("拒单")
    public Result rejection(@RequestBody OrdersRejectionDTO rejectionDTO) throws Exception{
        orderService.cancel(rejectionDTO.getId(), Orders.CANCELLED,rejectionDTO.getRejectionReason());
        return Result.success();
    }

    @PutMapping("/cancel")
    @ApiOperation("取消订单")
    public Result cancel(@RequestBody OrdersCancelDTO ordersCancelDTO) throws Exception{
        orderService.cancel(ordersCancelDTO.getId(), Orders.CANCELLED,ordersCancelDTO.getCancelReason());
        return Result.success();
    }



   @PutMapping("/delivery/{id}")
   @ApiOperation("派送订单")
   public Result delivery(@PathVariable Long id){
       orderService.confirm(id, Orders.DELIVERY_IN_PROGRESS);
       return Result.success();
   }

    @PutMapping("/confirm")
    @ApiOperation("接单")
    public Result confirm(@RequestBody OrdersConfirmDTO confirmDTO){
        orderService.confirm(confirmDTO.getId(), Orders.CONFIRMED);
        return Result.success();
    }


    @PutMapping("/complete/{id}")
    @ApiOperation("完成订单")
    public Result confirm(@PathVariable Long id){
        orderService.confirm(id, Orders.COMPLETED);
        return Result.success();
    }

}
