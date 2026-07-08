package com.sky.tool;

import com.sky.dto.OrdersPageQueryDTO;
import com.sky.result.PageResult;
import com.sky.service.OrderService;
import com.sky.vo.OrderVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class OrderTool implements STool{

    private final OrderService orderService;

    @Tool(description = "查询用户的历史订单列表，用于了解用户的口味偏好以便推荐。返回最近的订单记录")
    public PageResult queryUserOrders(
            @ToolParam(description = "用户ID") Long userId,
            @ToolParam(description = "页码，从1开始，默认为1") Integer page,
            @ToolParam(description = "每页条数，默认为5") Integer pageSize) {
        log.info("AI Tool - 查询用户{}的历史订单，page={}, pageSize={}", userId, page, pageSize);
        OrdersPageQueryDTO queryDTO = new OrdersPageQueryDTO();
        queryDTO.setUserId(userId);
        queryDTO.setPage(page != null ? page : 1);
        queryDTO.setPageSize(pageSize != null ? pageSize : 5);
        return orderService.pageQuery(queryDTO);
    }

    @Tool(description = "根据订单ID查询订单详情，包括订单中的菜品列表、金额、下单时间等")
    public OrderVO getOrderDetail(
            @ToolParam(description = "订单的ID") Long orderId) {
        log.info("AI Tool - 查询订单详情：{}", orderId);
        return orderService.queryOrders(orderId);
    }
}
