package com.sky.service.impl;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.databind.ser.Serializers;
import com.sky.context.BaseContext;
import com.sky.dto.ShoppingCartDTO;
import com.sky.entity.AddressBook;
import com.sky.entity.Dish;
import com.sky.entity.ShoppingCart;
import com.sky.mapper.AddressBookMapper;
import com.sky.mapper.DishMapper;
import com.sky.mapper.SetmealMapper;
import com.sky.mapper.ShoppingCartMapper;
import com.sky.service.ShoppingCartService;
import com.sky.vo.DishVO;
import com.sky.vo.SetmealVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
public class ShoppingCartServiceImpl extends ServiceImpl<ShoppingCartMapper, ShoppingCart> implements ShoppingCartService{

    @Autowired
    private ShoppingCartMapper shoppingCartMapper;
    @Autowired
    private DishMapper dishMapper;
    @Autowired
    private SetmealMapper setmealMapper;

    @Override
    public void addShoppingCart(ShoppingCartDTO shoppingCartDTO) {
        log.info("查询购物车：{}",shoppingCartDTO);
        ShoppingCart shoppingCart = new ShoppingCart();
        BeanUtils.copyProperties(shoppingCartDTO,shoppingCart);
        shoppingCart.setUserId(BaseContext.getCurrentId());
        List<ShoppingCart> slist = shoppingCartMapper.list(shoppingCart);

        if(slist != null && slist.size() > 0){
            ShoppingCart sc = slist.get(0);
            sc.setNumber(sc.getNumber() + 1);
            shoppingCartMapper.update(sc);
            return;
        }
        DishVO dishVo = dishMapper.queryById(shoppingCart.getDishId());
       if(dishVo != null) {
           Dish dish = new Dish();
           BeanUtils.copyProperties(dishVo, dish);
           shoppingCart.setName(dish.getName());
           shoppingCart.setImage(dish.getImage());
           shoppingCart.setAmount(dish.getPrice());
       }
       else {
           SetmealVO setmealVO = setmealMapper.queryById(shoppingCart.getSetmealId());
           BeanUtils.copyProperties(setmealVO, setmealVO);
           shoppingCart.setName(setmealVO.getName());
           shoppingCart.setImage(setmealVO.getImage());
           shoppingCart.setAmount(setmealVO.getPrice());
       }
       shoppingCart.setNumber(1);
       shoppingCart.setCreateTime(LocalDateTime.now());
       shoppingCartMapper.insert(shoppingCart);
    }

    @Override
    public void clean() {
        shoppingCartMapper.clean(
                new ShoppingCart().builder()
                        .userId(BaseContext.getCurrentId())
                        .build()
                );
    }

    @Override
    public void deleteById(ShoppingCartDTO shoppingCartDTO) {
        ShoppingCart shoppingCart = new ShoppingCart();
        BeanUtils.copyProperties(shoppingCartDTO,shoppingCart);
        shoppingCart.setUserId(BaseContext.getCurrentId());
        List<ShoppingCart> list = shoppingCartMapper.list(shoppingCart);
        if(list == null || list.size() == 0)return;
        for(ShoppingCart cart:list){
            if(cart.getNumber()>1) {
                cart.setNumber(cart.getNumber() - 1);
                shoppingCartMapper.update(cart);
            }
            else shoppingCartMapper.clean(cart);
        }
    }

    @Override
    public List<ShoppingCart> list() {
        log.info("查询用户ID为：{}的购物车",BaseContext.getCurrentId());
        ShoppingCart shoppingCart = new ShoppingCart();
        shoppingCart.setUserId(BaseContext.getCurrentId());
        return shoppingCartMapper.list(shoppingCart);
    }
}
