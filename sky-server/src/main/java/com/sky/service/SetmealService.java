package com.sky.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sky.dto.SetmealDTO;
import com.sky.dto.SetmealPageQueryDTO;
import com.sky.entity.Setmeal;
import com.sky.handler.exception.DeletionNotAllowedException;
import com.sky.result.PageResult;
import com.sky.result.Result;
import com.sky.vo.DishItemVO;
import com.sky.vo.SetmealVO;

import java.util.List;
import java.util.Set;

public interface SetmealService extends IService<Setmeal> {
    void addSetmeal(SetmealDTO setmealDTO);

    PageResult queryByForm(SetmealPageQueryDTO setmealPageQueryDTO);

    void startOrStop(Integer status, Long id) throws Exception;

    SetmealVO queryById(Long id);

    void delete(List<Long> ids) throws DeletionNotAllowedException, Exception;

    void edit(SetmealDTO setmealDTO);

    List<Setmeal> list(Setmeal setmeal);

    List<DishItemVO> getDishBySetmealId(Long id);
}
