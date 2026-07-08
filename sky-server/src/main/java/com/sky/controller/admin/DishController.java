package com.sky.controller.admin;

import com.github.pagehelper.Page;
import com.sky.dto.DishDTO;
import com.sky.dto.DishPageQueryDTO;
import com.sky.entity.Category;
import com.sky.entity.Dish;
import com.sky.result.PageResult;
import com.sky.result.Result;
import com.sky.service.DishService;
import com.sky.vo.DishItemVO;
import com.sky.vo.DishVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.models.auth.In;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.redis.RedisConnectionFailureException;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;

@Slf4j
@RequestMapping("/admin/dish")
@RestController
@Api(tags = "菜品控制")
public class DishController {

    @Autowired
    private DishService dishService;
    @Autowired
    private RedisTemplate redisTemplate;

    @PostMapping
    @ApiOperation("新增菜品")
    @CacheEvict(cacheNames = "dish",allEntries = true)
    public Result addDish(@RequestBody DishDTO dishDTO){
        dishService.addDish(dishDTO);
        cleanCache("dish_*");
        return Result.success();
    }
    @GetMapping("/page")
    @ApiOperation("菜品分页查询")
    public Result queryByPage(DishPageQueryDTO dishPageQueryDTO){
        PageResult pres = dishService.queryByPage(dishPageQueryDTO);
        return Result.success(pres);
    }
    @DeleteMapping
    @ApiOperation("菜品批量删除")
    @CacheEvict(cacheNames = "dish",allEntries = true)
    public Result deleteDish(@RequestParam List<Long> ids){
        log.info("菜品批量删除：{}",ids);
        dishService.deleteDish(ids);
        cleanCache("dish_*");
        return Result.success();
    }
    @PostMapping("/status/{status}")
    @ApiOperation("菜品起售停售")
    @CacheEvict(cacheNames = "dish",allEntries = true)
    public Result startOrStop(@PathVariable Integer status,Long id){
        dishService.startOrStop(status,id);
        cleanCache("dish_*");
        return Result.success();
    }
    @GetMapping("/{id}")
    @ApiOperation("根据id查询菜品")
    public Result queryById(@PathVariable Long id){
        log.info("查询菜品id：{}",id);
        DishVO dishVO = dishService.queryById(id);
        return Result.success(dishVO);
    }
    @GetMapping("/list")
    @ApiOperation("根据菜品分类id查询菜品")
    public Result queryByCatId(Long categoryId){
        Dish dish = new Dish().builder().categoryId(categoryId).build();
        List<DishVO> list = dishService.queryByCatId(dish);
        return Result.success(list);
    }
    @PutMapping
    @ApiOperation("修改菜品")
    @CacheEvict(cacheNames = "dish",allEntries = true)
    public Result updateDish(@RequestBody DishDTO dishDTO){
        dishService.updateDish(dishDTO);
        cleanCache("dish_*");
        return Result.success();
    }

    private void cleanCache(String pattern){
        try {
            Set keys = redisTemplate.keys(pattern);
            if (keys != null && !keys.isEmpty()) {
                redisTemplate.delete(keys);
            }
        } catch (RedisConnectionFailureException e) {
            log.warn("Redis unavailable, skip manual dish cache clean. pattern={}, error={}: {}",
                    pattern, e.getClass().getSimpleName(), e.getMessage());
        }
    }
}
