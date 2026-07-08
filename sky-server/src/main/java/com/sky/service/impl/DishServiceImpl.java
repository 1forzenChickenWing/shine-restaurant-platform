package com.sky.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.sky.constant.MessageConstant;
import com.sky.constant.StatusConstant;
import com.sky.dto.DishDTO;
import com.sky.dto.DishPageQueryDTO;
import com.sky.entity.AddressBook;
import com.sky.entity.Category;
import com.sky.entity.Dish;
import com.sky.entity.DishFlavor;
import com.sky.exception.DeletionNotAllowedException;
import com.sky.mapper.*;
import com.sky.mq.MenuMessagePublisher;
import com.sky.result.PageResult;
import com.sky.service.DishService;
import com.sky.vo.DishVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
public class DishServiceImpl extends ServiceImpl<DishMapper, Dish> implements  DishService {

    @Autowired
    private SetmealDishMapper setmealDishMapper;
    @Autowired
    private DishFlavorMapper dishFlavorMapper;
    @Autowired
    private DishMapper dishMapper;
    @Autowired
    private RedisTemplate<String,Object> redisTemplate;
    @Autowired
    private MenuMessagePublisher menuMessagePublisher;
    @Override
    @Transactional(propagation =  Propagation.REQUIRED,rollbackFor = Exception.class)
    public void addDish(DishDTO dishDTO) {
        try {
            Dish dish = new Dish();
            BeanUtils.copyProperties(dishDTO,dish);
            dishMapper.addDish(dish);
            Long id = dish.getId();
            List<DishFlavor> flavors = dishDTO.getFlavors();
            if(flavors != null && flavors.size() > 0)
            flavors.forEach(flavor -> flavor.setDishId(id));
            dishMapper.addDishFlavors(flavors);
            menuMessagePublisher.sendMenuRefresh("dish", "add", id);
        } finally {

        }
    }

    @Override
    public PageResult queryByPage(DishPageQueryDTO dishPageQueryDTO) {
        PageHelper.startPage(dishPageQueryDTO.getPage(),dishPageQueryDTO.getPageSize());
        Page<DishVO> dishVO = dishMapper.queryByPage(dishPageQueryDTO);
        return new PageResult(dishVO.getTotal(),dishVO.getResult());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteDish(List<Long> ids) {
        for(Integer status:dishMapper.getStatusByDishIds(ids))
          if(status == StatusConstant.ENABLE) throw new DeletionNotAllowedException(MessageConstant.DISH_ON_SALE);
        List<Long> sids = setmealDishMapper.getSetmealByDishIds(ids);
        if(sids != null && sids.size() > 0) throw new DeletionNotAllowedException(MessageConstant.DISH_BE_RELATED_BY_SETMEAL);
        dishFlavorMapper.deleteDishFlavorByIds(ids);
        dishMapper.deleteDishByIds(ids);
        menuMessagePublisher.sendMenuRefresh("dish", "delete", null);
    }

    @Override
    public void startOrStop(Integer status, Long id) {
        Dish dish = new Dish().builder()
                        .status(status)
                        .id(id)
                        .build();
        dishMapper.update(dish);
        menuMessagePublisher.sendMenuRefresh("dish", "status", id);
    }

    @Override
    public DishVO queryById(Long id) {
        DishVO dishVo = dishMapper.queryById(id);
        dishVo.setFlavors(dishFlavorMapper.queryByDishId(id));
        return dishVo;
    }

    @Override
    public List<DishVO> queryByCatId(Dish dish) {


//        String key = "dish_"+dish.getCategoryId();
//        List<DishVO> dishVOs = (List<DishVO>) redisTemplate.opsForValue().get(key);
//        if(dishVOs != null) return dishVOs;
        List<Dish> dishs = dishMapper.list(dish);
        List<DishVO> dishVOs = new java.util.ArrayList<>();
        for(Dish dish1:dishs) {
            DishVO dishVo = new DishVO();
            BeanUtils.copyProperties(dish1, dishVo);
            dishVOs.add(dishVo);
        }
        dishVOs.forEach(dishVO -> dishVO.setFlavors(dishFlavorMapper.queryByDishId(dishVO.getId())));
        //redisTemplate.opsForValue().set(key,dishVOs);
        return dishVOs;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateDish(DishDTO dishDTO) {
        Dish dish = new Dish();
        BeanUtils.copyProperties(dishDTO,dish);
        dishMapper.update(dish);
        dishFlavorMapper.deleteDishFlavorByIds(List.of(dish.getId()));
        List<DishFlavor> flavors = dishDTO.getFlavors();
        if(flavors != null && flavors.size() > 0) {
            System.out.println("这啥啊");
            dishDTO.getFlavors().forEach(flavor -> flavor.setDishId(dish.getId()));
            dishFlavorMapper.insert(dishDTO.getFlavors());
        }
        menuMessagePublisher.sendMenuRefresh("dish", "update", dishDTO.getId());
    }
}
