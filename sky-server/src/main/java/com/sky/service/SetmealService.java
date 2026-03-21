package com.sky.service;

import com.sky.dto.SetmealDTO;
import com.sky.dto.SetmealPageQueryDTO;
import com.sky.handler.exception.DeletionNotAllowedException;
import com.sky.result.PageResult;
import com.sky.vo.SetmealVO;

import java.util.List;

public interface SetmealService {
    void addSetmeal(SetmealDTO setmealDTO);

    PageResult queryByForm(SetmealPageQueryDTO setmealPageQueryDTO);

    void startOrStop(Integer status, Long id) throws Exception;

    SetmealVO queryById(Long id);

    void delete(List<Long> ids) throws DeletionNotAllowedException, Exception;

    void edit(SetmealDTO setmealDTO);
}
