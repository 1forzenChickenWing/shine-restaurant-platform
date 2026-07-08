package com.sky.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.sky.constant.MessageConstant;
import com.sky.constant.StatusConstant;
import com.sky.dto.SetmealDTO;
import com.sky.dto.SetmealPageQueryDTO;
import com.sky.entity.AddressBook;
import com.sky.entity.Dish;
import com.sky.entity.Setmeal;
import com.sky.entity.SetmealDish;
import com.sky.exception.SetmealEnableFailedException;
import com.sky.handler.exception.DeletionNotAllowedException;
import com.sky.mapper.AddressBookMapper;
import com.sky.mapper.SetmealDishMapper;
import com.sky.mapper.SetmealMapper;
import com.sky.mq.MenuMessagePublisher;
import com.sky.result.PageResult;
import com.sky.result.Result;
import com.sky.service.SetmealService;
import com.sky.vo.DishItemVO;
import com.sky.vo.SetmealVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;

@Service
public class SetmealServiceImpl extends ServiceImpl<SetmealMapper, Setmeal> implements SetmealService {

    @Autowired
    private SetmealMapper setmealMapper;
    @Autowired
    private SetmealDishMapper setmealDishMapper;
    @Autowired
    private MenuMessagePublisher menuMessagePublisher;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addSetmeal(SetmealDTO setmealDTO) {
        Setmeal setmeal = new Setmeal();
        BeanUtils.copyProperties(setmealDTO,setmeal);
        setmealMapper.addSetmeal(setmeal);
        List<SetmealDish> setmealDishes = setmealDTO.getSetmealDishes();
        if(setmealDishes == null || setmealDishes.size() == 0){
            menuMessagePublisher.sendMenuRefresh("setmeal", "add", setmeal.getId());
            return;
        }
        setmealDishes.forEach(dish -> dish.setSetmealId(setmeal.getId()));
        setmealDishMapper.addSetmealDish(setmealDishes);
        menuMessagePublisher.sendMenuRefresh("setmeal", "add", setmeal.getId());
    }

    @Override
    public PageResult queryByForm(SetmealPageQueryDTO setmealPageQueryDTO) {
        PageHelper.startPage(setmealPageQueryDTO.getPage(),setmealPageQueryDTO.getPageSize());
        Page<SetmealVO> page = setmealMapper.queryByForm(setmealPageQueryDTO);
        return new PageResult(page.getTotal(),page.getResult());
    }

    @Override
    public void startOrStop(Integer status, Long id) throws Exception{
        if(status == StatusConstant.ENABLE) {
            List<Dish> dishes = setmealDishMapper.getDishsBySetmealId(id);
            if (dishes == null || dishes.size() == 0) return;
            for (Dish dish : dishes) {
                if (dish.getStatus() == StatusConstant.DISABLE)
                    throw new SetmealEnableFailedException(MessageConstant.SETMEAL_ENABLE_FAILED);
            }
        }
        Setmeal setmeal = new Setmeal().builder()
                .status(status)
                .id(id)
                .build();
        setmealMapper.update(setmeal);
        menuMessagePublisher.sendMenuRefresh("setmeal", "status", id);
    }

    @Override
    public SetmealVO queryById(Long id) {
        SetmealVO setmealVO = setmealMapper.queryById(id);
        setmealVO.setSetmealDishes(setmealDishMapper.getDishBySetmealId(id));
        return setmealVO;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(List<Long> ids) throws Exception{
        List<Setmeal> setmeals = setmealMapper.queryByIds(ids);
        for(Setmeal s:setmeals){
            if(s.getStatus() == 1) throw new DeletionNotAllowedException(MessageConstant.SETMEAL_ON_SALE);
        }
        setmealMapper.delete(ids);
        setmealDishMapper.delete(ids);
        menuMessagePublisher.sendMenuRefresh("setmeal", "delete", null);
    }

    @Override
    public void edit(SetmealDTO setmealDTO) {
        Setmeal setmeal = new Setmeal();
        BeanUtils.copyProperties(setmealDTO,setmeal);
        setmealMapper.update(setmeal);
        setmealDishMapper.delete(Collections.singletonList(setmealDTO.getId()));
        List<SetmealDish> setmealDishes = setmealDTO.getSetmealDishes();
        if(setmealDishes == null || setmealDishes.size() == 0){
            menuMessagePublisher.sendMenuRefresh("setmeal", "update", setmealDTO.getId());
            return;
        }
        setmealDishes.forEach(dish -> dish.setSetmealId(setmealDTO.getId()));
        setmealDishMapper.addSetmealDish(setmealDishes);
        menuMessagePublisher.sendMenuRefresh("setmeal", "update", setmealDTO.getId());
    }

    @Override
    public List<Setmeal> list(Setmeal setmeal) {
       return setmealMapper.queryByCatId(setmeal);
    }

    @Override
    public List<DishItemVO> getDishBySetmealId(Long id) {
        return setmealDishMapper.getDishesBySetmealId(id);
    }

}
