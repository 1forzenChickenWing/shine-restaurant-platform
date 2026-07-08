package com.sky.controller.user;

import com.google.errorprone.annotations.concurrent.LockMethod;
import com.sky.constant.StatusConstant;
import com.sky.entity.Category;
import com.sky.entity.Dish;
import com.sky.result.Result;
import com.sky.service.DishService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RequestMapping("/user/dish")
@Api(tags = "C端菜品浏览接口")
@RestController("userDishController")
public class DishController {

    @Autowired
    private DishService dishService;

    @GetMapping("/list")
    @ApiOperation("根据分类id查询菜品")
    @Cacheable(cacheNames = "dish",key = "#id")
    public Result queryById(@RequestParam("categoryId") Long id){
        log.info("根据id：{}查询菜品",id);
        Dish dish = new Dish().builder().categoryId(id).status(StatusConstant.ENABLE).build();
        return Result.success(dishService.queryByCatId(dish));
    }

}
