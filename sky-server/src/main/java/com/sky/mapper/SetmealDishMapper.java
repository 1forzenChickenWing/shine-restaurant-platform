package com.sky.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.sky.entity.Dish;
import com.sky.entity.SetmealDish;
import com.sky.vo.DishItemVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface SetmealDishMapper extends BaseMapper<SetmealDish> {
    List<Long> getSetmealByDishIds(List<Long> ids);

    void addSetmealDish(List<SetmealDish> setmealDishes);
    @Select("select * from setmeal_dish where setmeal_id = #{id}")
    List<SetmealDish> getDishBySetmealId(Long id);

    void delete(List<Long> ids);

    List<Dish> getDishsBySetmealId(Long id);
    @Select("select d.name,s.copies,d.image,d.description from dish d join setmeal_dish s on d.id = s.dish_id where s.setmeal_id = #{id}")
    List<DishItemVO> getDishesBySetmealId(Long id);
}
