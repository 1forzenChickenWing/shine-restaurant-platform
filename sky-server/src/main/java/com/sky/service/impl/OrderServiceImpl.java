package com.sky.service.impl;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.sky.constant.MessageConstant;
import com.sky.context.BaseContext;
import com.sky.dto.OrdersPageQueryDTO;
import com.sky.dto.OrdersSubmitDTO;
import com.sky.entity.AddressBook;
import com.sky.entity.OrderDetail;
import com.sky.entity.Orders;
import com.sky.entity.ShoppingCart;
import com.sky.exception.AddressBookBusinessException;
import com.sky.exception.ShoppingCartBusinessException;
import com.sky.mapper.AddressBookMapper;
import com.sky.mapper.OrderDetailMapper;
import com.sky.mapper.OrdersMapper;
import com.sky.mapper.ShoppingCartMapper;
import com.sky.result.PageResult;
import com.sky.service.OrderService;
import com.sky.service.UserService;
import com.sky.vo.OrderSubmitVO;
import com.sky.vo.OrderVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class OrderServiceImpl implements OrderService {

    @Autowired
    private ShoppingCartMapper shoppingCartMapper;
    @Autowired
    private OrdersMapper ordersMapper;
    @Autowired
    private OrderDetailMapper orderDetailMapper;
    @Autowired
    private AddressBookMapper addressBookMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrderSubmitVO submit(OrdersSubmitDTO ordersSubmitDTO) {
        AddressBook addressBook = addressBookMapper.queryById(ordersSubmitDTO.getAddressBookId());
        if(addressBook == null)
            throw new AddressBookBusinessException(MessageConstant.ADDRESS_BOOK_IS_NULL);
        // 新建订单（拷贝订单传输对象）
        Orders orders = new Orders();
        BeanUtils.copyProperties(ordersSubmitDTO, orders);
        orders.setOrderTime(LocalDateTime.now());
        orders.setPayStatus(Orders.UN_PAID);
        orders.setStatus(Orders.PENDING_PAYMENT);
        orders.setNumber(String.valueOf(System.currentTimeMillis()));
        orders.setPhone(addressBook.getPhone());
        orders.setAddress(addressBook.getDetail());
        orders.setConsignee(addressBook.getConsignee());
        orders.setUserId(BaseContext.getCurrentId());
        // 查询用户购物车菜品，每个菜品封装到一个订单明细表并将订单id字段设为本订单的id
        List<ShoppingCart> list = shoppingCartMapper.list(new ShoppingCart().builder().userId(BaseContext.getCurrentId()).build());
        if(list == null || list.size() == 0)throw new ShoppingCartBusinessException(MessageConstant.SHOPPING_CART_IS_NULL);
        List<OrderDetail> orderDetailList =new ArrayList<>();
        ordersMapper.insert(orders);
        for(ShoppingCart cart : list){
            OrderDetail orderDetail = new OrderDetail();
            BeanUtils.copyProperties(cart, orderDetail);
            orderDetail.setOrderId(orders.getId());
            orderDetailList.add(orderDetail);
        }
        // 将金额封装到订单对象中
        shoppingCartMapper.clean(new ShoppingCart().builder().userId(BaseContext.getCurrentId()).build());
        // 插入订单表和订单明细表

        orderDetailMapper.insertBatch(orderDetailList);
        // 将订单封装到VO对象中并返回
        OrderSubmitVO orderSubmitVO = new OrderSubmitVO().builder()
                .orderAmount(orders.getAmount())
                .orderNumber(orders.getNumber())
                .orderTime(orders.getOrderTime())
                .build();
        return orderSubmitVO;
    }

    @Override
    public OrderVO queryOrders(Long id) {
        // 查询订单表
        Orders orders = new Orders();
        List<Orders> list = ordersMapper.select(orders);
        // 通过订单id查询订单明细表
        List<OrderDetail> orderDetailList =orderDetailMapper.queryByOrderId(id);
        // 封装到OrderVO对象中并返回
        OrderVO orderVO = new OrderVO();
        BeanUtils.copyProperties(list.get(0), orderVO);
        orderVO.setOrderDetailList(orderDetailList);
        return orderVO;
    }

    @Override
    public PageResult pageQuery(OrdersPageQueryDTO ordersPageQueryDTO) {
        PageHelper.startPage(ordersPageQueryDTO.getPage(), ordersPageQueryDTO.getPageSize());
        Orders orders = new Orders().builder()
                .status(ordersPageQueryDTO.getStatus())
                .userId(BaseContext.getCurrentId())
                .build();
        Page<Orders> ordersList = ordersMapper.selectByPage(orders);
        List<OrderVO> orderVOList = new ArrayList<>();
        for(Orders orders1 : ordersList.getResult()){
            OrderVO orderVO = new OrderVO();
            BeanUtils.copyProperties(orders1, orderVO);
            orderVO.setOrderDetailList(orderDetailMapper.queryByOrderId(orders1.getId()));
            orderVOList.add(orderVO);
        }
        return new PageResult(ordersList.getTotal(), orderVOList);
    }
}
