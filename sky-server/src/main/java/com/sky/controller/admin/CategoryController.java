package com.sky.controller.admin;

import com.github.pagehelper.Page;
import com.sky.dto.CategoryDTO;
import com.sky.dto.CategoryPageQueryDTO;
import com.sky.entity.Category;
import com.sky.result.PageResult;
import com.sky.result.Result;
import com.sky.service.CategoryService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RequestMapping("/admin/category")
@RestController
@Api(tags = "菜品分类")
public class CategoryController {

    @Autowired
    private CategoryService categoryService;
    @GetMapping("/page")
    @ApiOperation("分页查询菜品分类")
    public Result pageQuery(CategoryPageQueryDTO categoryPageQueryDTO) {
        log.info("分页查询");
        PageResult pres = categoryService.pageQuery(categoryPageQueryDTO);
        return Result.success(pres);
    }
    @PostMapping("/status/{status}")
    @ApiOperation("启用/禁用分类")
    public Result startOrStop(@PathVariable Integer status,Long id){
        if(status == 0)log.info("禁用分类id:{}",id);
        if(status == 1)log.info("启用分类id:{}",id);
        categoryService.startOrStop(status,id);
        return Result.success();
    }
    @PostMapping
    @ApiOperation("新增分类")
    public Result save(@RequestBody CategoryDTO categoryDTO){
        log.info("新增分类:{}",categoryDTO.getName());
        categoryService.save(categoryDTO);
        return Result.success();
    }
    @GetMapping("/list")
    @ApiOperation("根据类型查找")
    public Result queryByType(Integer type){
        log.info("类型为：{}",type);
        List<Category> cat = categoryService.queryByType(type);
        return Result.success(cat);
    }
    @DeleteMapping
    @ApiOperation("根据id删除分类")
    public Result deleteById(Integer id) throws Exception {
        log.info("删除分类id：{}",id);
        categoryService.deleteById(id);
        return Result.success();
    }
    @PutMapping
    @ApiOperation("修改分类")
    public Result updateCategory(@RequestBody CategoryDTO categoryDTO){
        categoryService.updateCategory(categoryDTO);
        return Result.success();
    }
}