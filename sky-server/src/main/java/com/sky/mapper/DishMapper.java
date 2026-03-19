package com.sky.mapper;

import com.sky.ano.AutoFill;
import com.sky.entity.Dish;
import com.sky.entity.DishFlavor;
import com.sky.enumeration.OperationType;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Mapper
public interface DishMapper {
    @Select("select count(category_id) from dish where category_id = #{id}")
    Integer queryByCatId(Integer id);
    @AutoFill(OperationType.INSERT)
    void addDish(Dish dish);
    void addDishFlavors(List<DishFlavor> flavors);
}
