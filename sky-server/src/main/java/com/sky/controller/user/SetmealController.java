package com.sky.controller.user;


import com.sky.constant.StatusConstant;
import com.sky.entity.Setmeal;
import com.sky.result.Result;
import com.sky.service.SetmealService;
import com.sky.vo.DishItemVO;
import com.sky.vo.SetmealVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Slf4j
@RequestMapping("/user/setmeal")
@Api(tags = "C端套餐接口")
@RestController("userSetmealController")
public class SetmealController {

    @Autowired
    private SetmealService setmealService;

    @GetMapping("/list")
    @ApiOperation("根据分类查询套餐")
    @Cacheable(cacheNames = "setmeal",key = "#categoryId")
    public Result<List<Setmeal>> list(Long categoryId){
        log.info("查询分类id：{}",categoryId);
        Setmeal setmeal = new Setmeal().builder().categoryId(categoryId).status(StatusConstant.ENABLE).build();
        return Result.success(setmealService.list(setmeal));
    }

    @GetMapping("/dish/{id}")
    @ApiOperation("根据套餐id查询包含的菜品列表")
    @Cacheable(cacheNames = "setmeal" +
            "",key = "#id")
    public Result<List<DishItemVO>> dishList(@PathVariable Long id){
        log.info("查询套餐id：{}",id);
        return Result.success(setmealService.getDishBySetmealId(id));
    }

}
