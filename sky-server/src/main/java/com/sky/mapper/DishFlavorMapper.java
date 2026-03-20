package com.sky.mapper;


import com.sky.ano.AutoFill;
import com.sky.entity.DishFlavor;
import com.sky.enumeration.OperationType;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface DishFlavorMapper {
    void deleteDishFlavorByIds(List<Long> ids);

    @Select("select * from dish_flavor where dish_id = #{id}")
    List<DishFlavor> queryByDishId(Integer id);

    @AutoFill(OperationType.INSERT)
    void insert(List<DishFlavor> flavors);
}
