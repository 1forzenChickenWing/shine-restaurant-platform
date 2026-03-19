package com.sky.service.impl;

import com.sky.dto.DishDTO;
import com.sky.entity.Dish;
import com.sky.entity.DishFlavor;
import com.sky.mapper.DishMapper;
import com.sky.service.DishService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
public class DishServiceImpl implements DishService {

    @Autowired
    private DishMapper dishMapper;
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
        } finally {

        }
    }
}
