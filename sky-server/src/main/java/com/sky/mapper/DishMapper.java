package com.sky.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.github.pagehelper.Page;
import com.sky.ano.AutoFill;
import com.sky.dto.DishPageQueryDTO;
import com.sky.entity.Category;
import com.sky.entity.Dish;
import com.sky.entity.DishFlavor;
import com.sky.enumeration.OperationType;
import com.sky.vo.DishVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Mapper
public interface DishMapper extends BaseMapper<Dish>{
    @Select("select count(category_id) from dish where category_id = #{id}")
    Integer queryCountByCatId(Integer id);
    @AutoFill(OperationType.INSERT)
    void addDish(Dish dish);
    void addDishFlavors(List<DishFlavor> flavors);

    Page<DishVO> queryByPage(DishPageQueryDTO dishPageQueryDTO);

    void deleteDishByIds(List<Long> ids);

    List<Integer> getStatusByDishIds(List<Long> ids);

    @AutoFill(OperationType.UPDATE)
    void update(Dish dish);
    @Select("select * from dish where id = #{id}")
    DishVO queryById(Long id);
    @Select("select  * from dish where category_id = #{id}")
    List<DishVO> queryByCatId(Long id);

    List<Dish> list(Dish dish);
}
