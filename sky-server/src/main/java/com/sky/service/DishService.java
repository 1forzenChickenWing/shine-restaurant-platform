package com.sky.service;

import com.sky.dto.DishDTO;
import com.sky.dto.DishPageQueryDTO;
import com.sky.entity.Category;
import com.sky.result.PageResult;
import com.sky.vo.DishVO;

import java.util.List;

public interface DishService {
    void addDish(DishDTO dishDTO);

    PageResult queryByPage(DishPageQueryDTO dishPageQueryDTO);

    void deleteDish(List<Long> ids);

    void startOrStop(Integer status, Long id);

    DishVO queryById(Integer id);

    List<DishVO> queryByCatId(Long id);

    void updateDish(DishDTO dishDTO);
}
