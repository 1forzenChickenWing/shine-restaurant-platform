package com.sky.tool;

import com.sky.entity.Category;
import com.sky.service.CategoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class CategoryTool implements STool {

    private final CategoryService categoryService;

    @Tool(description = "查询所有可用的菜品分类列表（如热菜、凉菜、汤品、主食等），返回分类名称和ID")
    public List<Category> queryDishCategories() {
        log.info("AI Tool - 查询菜品分类列表");
        return categoryService.queryByType(1);
    }

    @Tool(description = "查询所有可用的套餐分类列表（如超值套餐、商务套餐等），返回分类名称和ID")
    public List<Category> querySetmealCategories() {
        log.info("AI Tool - 查询套餐分类列表");
        return categoryService.queryByType(2);
    }
}
