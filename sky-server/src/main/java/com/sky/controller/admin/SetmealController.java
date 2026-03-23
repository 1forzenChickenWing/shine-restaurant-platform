package com.sky.controller.admin;

import com.sky.dto.SetmealDTO;
import com.sky.dto.SetmealPageQueryDTO;
import com.sky.result.PageResult;
import com.sky.result.Result;
import com.sky.service.SetmealService;
import com.sky.vo.SetmealVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RequestMapping("/admin/setmeal")
@RestController
@Api(tags = "套餐管理")
public class SetmealController {

    @Autowired
    private SetmealService setmealService;

    @PostMapping
    @ApiOperation("新增套餐")
    @CacheEvict(cacheNames = "setmeal",allEntries = true)
    public Result addSetmeal(@RequestBody SetmealDTO setmealDTO){
        log.info("新增套餐：{}",setmealDTO);
        setmealService.addSetmeal(setmealDTO);
        return Result.success();
    }
    @GetMapping("/page")
    @ApiOperation("套餐分页查询")
    public Result queryByForm(SetmealPageQueryDTO setmealPageQueryDTO){
        log.info("套餐分页查询,页:{},项:{}",setmealPageQueryDTO.getPage(),setmealPageQueryDTO.getPageSize());
        PageResult pres = setmealService.queryByForm(setmealPageQueryDTO);
        return Result.success(pres);
    }
    @PostMapping("/status/{status}")
    @ApiOperation("套餐启用禁用")
    @CacheEvict(cacheNames = "setmeal",allEntries = true)
    public Result startOrStop(@PathVariable Integer status,Long id) throws Exception{
        if(status == 1)log.info("套餐启用:{}",id);
        if(status == 0)log.info("套餐禁用:{}",id);
        setmealService.startOrStop(status,id);
        return Result.success();
    }

    @GetMapping("/{id}")
    @ApiOperation("查询套餐")
    public Result queryById(@PathVariable Long id){
        log.info("查询套餐id:{}",id);
        SetmealVO setmealVO = setmealService.queryById(id);
        return Result.success(setmealVO);
    }

    @DeleteMapping
    @ApiOperation("删除套餐")
    @CacheEvict(cacheNames = "setmeal",allEntries = true)
    public Result delete(@RequestParam List<Long> ids) throws Exception{
        log.info("删除套餐:{}",ids);
        setmealService.delete(ids);
        return Result.success();
    }

    @PutMapping
    @ApiOperation("编辑套餐")
    @CacheEvict(cacheNames = "setmeal",allEntries = true)
    public Result edit(@RequestBody SetmealDTO setmealDTO){
        log.info("编辑套餐:{}",setmealDTO);
        setmealService.edit(setmealDTO);
        return Result.success();
    }
}
