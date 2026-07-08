package com.sky.tool;

import com.sky.constant.StatusConstant;
import com.sky.entity.Setmeal;
import com.sky.service.SetmealService;
import com.sky.vo.DishItemVO;
import com.sky.vo.SetmealVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class SetmealTool implements STool{

    private final SetmealService setmealService;

    @Tool(description = "根据分类ID查询该分类下的所有在售套餐列表，返回套餐名称、价格和描述")
    public List<Setmeal> querySetmealsByCategory(
            @ToolParam(description = "套餐分类的ID") Long categoryId) {
        log.info("AI Tool - 查询分类{}下的套餐", categoryId);
        Setmeal setmeal = Setmeal.builder()
                .categoryId(categoryId)
                .status(StatusConstant.ENABLE)
                .build();
        return setmealService.list(setmeal);
    }

    @Tool(description = "根据套餐ID查询套餐的详细信息，包括价格、描述等")
    public SetmealVO getSetmealDetail(
            @ToolParam(description = "套餐的ID") Long setmealId) {
        log.info("AI Tool - 查询套餐详情：{}", setmealId);
        return setmealService.queryById(setmealId);
    }

    @Tool(description = "根据套餐ID查询该套餐包含的所有菜品明细（菜品名称、份数、图片等）")
    public List<DishItemVO> getSetmealDishes(
            @ToolParam(description = "套餐的ID") Long setmealId) {
        log.info("AI Tool - 查询套餐{}包含的菜品", setmealId);
        return setmealService.getDishBySetmealId(setmealId);
    }
}
