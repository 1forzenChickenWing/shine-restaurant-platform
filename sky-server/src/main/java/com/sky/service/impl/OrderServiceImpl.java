package com.sky.service.impl;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.sky.constant.MessageConstant;
import com.sky.context.BaseContext;
import com.sky.dto.OrdersPageQueryDTO;
import com.sky.dto.OrdersPaymentDTO;
import com.sky.dto.OrdersSubmitDTO;
import com.sky.entity.*;
import com.sky.exception.AddressBookBusinessException;
import com.sky.exception.OrderBusinessException;
import com.sky.exception.ShoppingCartBusinessException;
import com.sky.lock.RateLimiter;
import com.sky.mapper.AddressBookMapper;
import com.sky.mapper.OrderDetailMapper;
import com.sky.mapper.OrdersMapper;
import com.sky.mapper.ShoppingCartMapper;
import com.sky.mq.OrderMessagePublisher;
import com.sky.result.PageResult;
import com.sky.service.OrderService;
import com.sky.service.UserService;
import com.sky.utils.HttpClientUtil;
import com.sky.utils.WeChatPayUtil;
import com.sky.vo.OrderPaymentVO;
import com.sky.vo.OrderStatisticsVO;
import com.sky.vo.OrderSubmitVO;
import com.sky.vo.OrderVO;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Slf4j
@Service
public class OrderServiceImpl extends ServiceImpl<OrdersMapper,Orders> implements OrderService {

    @Autowired
    private ShoppingCartMapper shoppingCartMapper;
    @Autowired
    private OrdersMapper ordersMapper;
    @Autowired
    private OrderDetailMapper orderDetailMapper;
    @Autowired
    private AddressBookMapper addressBookMapper;
    @Autowired
    private WeChatPayUtil weChatPayUtil;
    @Autowired
    private UserService userService;
    @Value("${sky.shop.address}")
    private String shopAddress;
    @Value("${sky.baidu.ak}")
    private String baiduMapAK;
    @Autowired
    private OrderMessagePublisher orderMessagePublisher;
    @Autowired
    private RedissonClient redissonClient;
    @Autowired
    private RateLimiter rateLimiter;
    @Autowired
    private PlatformTransactionManager transactionManager;
    private TransactionTemplate transactionTemplate;

    @PostConstruct
    private void initTransactionTemplate() {
        // 编程式事务：把下单事务包在 Redisson 锁内部，保证"先拿锁 -> 开事务 -> 提交事务 -> 释放锁"的顺序，
        // 避免"锁释放早于事务提交"导致下一个请求读到未提交的购物车数据，产生重复订单。
        this.transactionTemplate = new TransactionTemplate(transactionManager);
    }

    @Override
    public OrderSubmitVO submit(OrdersSubmitDTO ordersSubmitDTO) {
        // 防重提交：同一用户同时只允许一笔下单在处理。
        // 锁在事务外 —— 先拿锁，再用 TransactionTemplate 开事务，事务提交后才在 finally 释放锁。
        Long userId = BaseContext.getCurrentId();
        RLock lock = redissonClient.getLock("order:submit:lock:" + userId);
        boolean acquired;
        try {
            // waitTime=0：第二次重复提交立刻失败，让用户明确感知"请勿重复提交"，而不是排队等待。
            acquired = lock.tryLock(0, 15, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new OrderBusinessException(MessageConstant.ORDER_REPEAT_SUBMIT);
        }
        if (!acquired) {
            throw new OrderBusinessException(MessageConstant.ORDER_REPEAT_SUBMIT);
        }
        try {
            return transactionTemplate.execute(status -> doSubmit(ordersSubmitDTO));
        } finally {
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }

    private OrderSubmitVO doSubmit(OrdersSubmitDTO ordersSubmitDTO) {
        AddressBook addressBook = addressBookMapper.queryById(ordersSubmitDTO.getAddressBookId());
        if(addressBook == null)
            throw new AddressBookBusinessException(MessageConstant.ADDRESS_BOOK_IS_NULL);
        checkOutOfRange(addressBook.getCityName()+addressBook.getDistrictName()+addressBook.getDetail());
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
        orders.setId(id);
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

        Page<Orders> ordersList = ordersMapper.selectByPage(ordersPageQueryDTO);
        List<OrderVO> orderVOList = new ArrayList<>();
        if(ordersList != null && ordersList.size() > 0)
        for(Orders orders1 : ordersList.getResult()){
            OrderVO orderVO = new OrderVO();
            BeanUtils.copyProperties(orders1, orderVO);
            orderVO.setOrderDetailList(orderDetailMapper.queryByOrderId(orders1.getId()));
            orderVO.setOrderDishes(String.join("",orderDetailMapper.queryByOrderId(orders1.getId()).stream().map(detail ->
                detail.getName()+"*"+detail.getNumber()
            ).collect(Collectors.toList())));
            orderVOList.add(orderVO);
        }
        return new PageResult(ordersList.getTotal(), orderVOList);
    }

    @Override
    public void cancel(Long id) {
        Orders orders = ordersMapper.queryById(id);
        if(orders == null) throw new OrderBusinessException(MessageConstant.ORDER_NOT_FOUND);
        Orders orders1 = new Orders();
        orders1.setId(orders.getId());
        orders1.setStatus(Orders.CANCELLED);
        orders1.setCancelReason(MessageConstant.USER_CANCELED);
        orders1.setCancelTime(LocalDateTime.now());
        ordersMapper.update(orders1);
    }

    @Override
    public OrderPaymentVO payment(OrdersPaymentDTO ordersPaymentDTO)throws Exception{
        Long userId = BaseContext.getCurrentId();
        User user = userService.queryById(userId);

//        JSONObject jsonObject = weChatPayUtil.pay(ordersPaymentDTO.getOrderNumber(),
//                new BigDecimal(0.01),
//                "智能餐饮订单",
//                user.getOpenid());
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("code","ORDERPAI");
        if(jsonObject.getString("code") != null && jsonObject.getString("code").equals("ORDERPAID")){
            throw new OrderBusinessException(MessageConstant.ORDER_PAID);
        }
//        OrderPaymentVO orderPaymentVO = jsonObject.toJavaObject(OrderPaymentVO.class);
//        orderPaymentVO.setPackageStr(jsonObject.getString("package"));
        OrderPaymentVO orderPaymentVO = new OrderPaymentVO();
        orderPaymentVO.setNonceStr(UUID.randomUUID().toString());
        orderPaymentVO.setPackageStr(UUID.randomUUID().toString());
        orderPaymentVO.setPaySign(UUID.randomUUID().toString());
        orderPaymentVO.setSignType(UUID.randomUUID().toString());
        orderPaymentVO.setTimeStamp(UUID.randomUUID().toString());

        paySuccess(ordersPaymentDTO.getOrderNumber());

        return orderPaymentVO;
    }

    @Override
    public void paySuccess(String outTradeNo) throws Exception {

        List<Orders> ordersList = ordersMapper.select(Orders.builder()
                .number(outTradeNo)
                .build()
        );
        if(ordersList == null || ordersList.isEmpty()){
            throw new OrderBusinessException(MessageConstant.ORDER_NOT_FOUND);
        }
        Orders orders = ordersList.get(0);

        Orders orders1 = Orders.builder()
                .id(orders.getId())
                .status(Orders.TO_BE_CONFIRMED)
                .payStatus(Orders.PAID)
                .checkoutTime(LocalDateTime.now())
                .build();
        ordersMapper.update(orders1);

        orderMessagePublisher.sendOrderPaid(orders.getId(), orders.getNumber());
    }

    @Override
    public void oneMore(Long id) {
        List<OrderDetail> list = orderDetailMapper.queryByOrderId(id);
        List<ShoppingCart> shoppingCartList = new ArrayList<>();
        for(OrderDetail orderDetail:list){
            ShoppingCart shoppingCart = new ShoppingCart();
            BeanUtils.copyProperties(orderDetail,shoppingCart);
            shoppingCart.setUserId(BaseContext.getCurrentId());
            shoppingCart.setCreateTime(LocalDateTime.now());
            shoppingCartList.add(shoppingCart);
        }
        shoppingCartMapper.insertBatch(shoppingCartList);
    }

    @Override
    public OrderStatisticsVO queryCountByOrdersStatus() {

        Integer confirm = ordersMapper.countStatus(Orders.CONFIRMED);
        Integer deliveryInProgress = ordersMapper.countStatus(Orders.DELIVERY_IN_PROGRESS);
        Integer toBeConfirm = ordersMapper.countStatus(Orders.TO_BE_CONFIRMED);
        OrderStatisticsVO orderStatisticsVO = new OrderStatisticsVO();
        orderStatisticsVO.setToBeConfirmed(toBeConfirm);
        orderStatisticsVO.setDeliveryInProgress(deliveryInProgress);
        orderStatisticsVO.setConfirmed(confirm);
        return orderStatisticsVO;
    }

    @Override
    public void confirm(Long id,Integer status) {
        List<Orders> select = ordersMapper.select(Orders.builder().id(id).build());
        if(select == null || select.isEmpty())return;
        Orders orders = select.get(0);
        if(orders.getStatus() != status - 1)throw new OrderBusinessException(MessageConstant.SET_STATUS_FAILED);
        Orders orders1 = new Orders();
        orders1.setId(orders.getId());
        orders1.setStatus(status);
        if(status == Orders.COMPLETED)orders1.setCheckoutTime(LocalDateTime.now());
        ordersMapper.update(orders1);
    }
    @Override
    public void cancel(Long id, Integer cancelled, String rejectionReason) throws Exception {
        List<Orders> select = ordersMapper.select(Orders.builder().id(id).build());
        if(select == null || select.isEmpty())return;
        Orders orders = select.get(0);
        Integer payStatus = orders.getPayStatus();
        if(payStatus == Orders.PAID){
//            String refund = weChatPayUtil.refund(
//                    orders.getNumber(),
//                    orders.getNumber(),
//                    new BigDecimal(0.01),
//                    new BigDecimal(0.01));
            String refund = orders.getAmount().toString();
            log.info("申请退款：{}",refund);
        }
        Orders orders1 = new Orders();
        orders1.setId(orders.getId());
        orders1.setStatus(cancelled);
        orders1.setCancelReason(rejectionReason);
        orders1.setCancelTime(LocalDateTime.now());
        ordersMapper.update(orders1);
    }

    @Override
    public void reminder(Long id) throws Exception {
        // 催单限流：同一用户对同一订单 60 秒内最多 3 次，防止刷接口打扰商家。
        // 用 Lua 脚本保证"计数 + 判阈值 + 设过期"原子执行，避免并发下两条请求都读到未超限而双双放行。
        Long userId = BaseContext.getCurrentId();
        boolean allowed = rateLimiter.tryAcquire(
                "order:reminder:limit:" + userId + ":" + id, 3, 60);
        if (!allowed) {
            throw new OrderBusinessException(MessageConstant.ORDER_REMINDER_TOO_FREQUENT);
        }
        List<Orders> select = ordersMapper.select(Orders.builder().id(id).build());
        if(select == null || select.isEmpty())throw new OrderBusinessException(MessageConstant.ORDER_NOT_FOUND);
        Orders orders = select.get(0);
        orderMessagePublisher.sendOrderReminder(id, orders.getNumber());
    }

    private void checkOutOfRange(String address){
        Map map = new HashMap();
        map.put("address",shopAddress);
        map.put("output","json");
        map.put("ak",baiduMapAK);

        String shopCoordinate = HttpClientUtil.doGet("https://api.map.baidu.com/geocoding/v3",map);
        JSONObject jsonObject = JSONObject.parseObject(shopCoordinate);
        if(!jsonObject.getString("status").equals("0")) throw new OrderBusinessException(MessageConstant.ADDRESS_ANALYSIS_FAILED);
        JSONObject location = jsonObject.getJSONObject("result").getJSONObject("location");
        String  lat = location.getString("lat");
        String  lng = location.getString("lng");
        String shopLngLat = lat + "," + lng;

        map.put("address",address);
        String userCoordinate = HttpClientUtil.doGet("https://api.map.baidu.com/geocoding/v3",map);
        jsonObject = JSONObject.parseObject(userCoordinate);
        if(!jsonObject.getString("status").equals("0")) throw new OrderBusinessException(MessageConstant.ADDRESS_ANALYSIS_FAILED);
        location = jsonObject.getJSONObject("result").getJSONObject("location");
        lat = location.getString("lat");
        lng = location.getString("lng");
        String userLngLat = lat + "," + lng;

        map.put("origin",shopLngLat);
        map.put("destination",userLngLat);
        map.put("steps_info","0");

        String json = HttpClientUtil.doGet("https://api.map.baidu.com/directionlite/v1/driving",map);
        jsonObject = JSONObject.parseObject(json);
        System.out.println(shopAddress);
        System.out.println(address);
        if(!jsonObject.getString("status").equals("0"))throw new OrderBusinessException(MessageConstant.ADDRESS_PLANNING_FAILED);

        JSONObject result = jsonObject.getJSONObject("result");
        JSONArray jsonArray = (JSONArray) result.get("routes");
        Integer distance = (Integer) ((JSONObject)jsonArray.get(0)).get("distance");
        if(distance > 5000){
            throw new OrderBusinessException(MessageConstant.BEYOND_ESCOPE);
        }
    }
}
