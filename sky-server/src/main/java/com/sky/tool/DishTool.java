package com.sky.tool;

import com.sky.constant.StatusConstant;
import com.sky.entity.Dish;
import com.sky.mapper.DishMapper;
import com.sky.service.DishService;
import com.sky.vo.DishVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class DishTool implements STool{

    private final DishService dishService;
    private final DishMapper dishMapper;

    @Tool(description = "根据分类ID查询该分类下的所有在售菜品列表，返回菜品名称、价格和描述")
    public List<DishVO> queryDishesByCategory(
            @ToolParam(description = "菜品分类的ID") Long categoryId) {
        log.info("AI Tool - 查询分类{}下的菜品", categoryId);
        Dish dish = Dish.builder()
                .categoryId(categoryId)
                .status(StatusConstant.ENABLE)
                .build();
        return dishService.queryByCatId(dish);
    }

    @Tool(description = "根据菜品ID查询菜品的详细信息，包括价格、描述、口味选择等")
    public DishVO getDishDetail(
            @ToolParam(description = "菜品的ID") Long dishId) {
        log.info("AI Tool - 查询菜品详情：{}", dishId);
        return dishService.queryById(dishId);
    }

    @Tool(description = "根据关键词搜索菜品，按名称模糊匹配，返回匹配的在售菜品列表。可用于用户说'想吃辣的'、'有没有鱼香肉丝'等场景")
    public List<Dish> searchDishes(
            @ToolParam(description = "搜索关键词，如'鱼香肉丝'、'麻辣'、'鸡肉'等") String keyword) {
        log.info("AI Tool - 搜索菜品：{}", keyword);
        Dish dish = Dish.builder()
                .name(keyword)
                .status(StatusConstant.ENABLE)
                .build();
        return dishMapper.list(dish);
    }
}
