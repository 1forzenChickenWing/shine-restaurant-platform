package com.sky.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.github.pagehelper.Page;
import com.sky.ano.AutoFill;
import com.sky.dto.SetmealPageQueryDTO;
import com.sky.entity.Setmeal;
import com.sky.enumeration.OperationType;
import com.sky.vo.SetmealVO;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface SetmealMapper extends BaseMapper<Setmeal> {
    @Select("select count(category_id) from setmeal where category_id = #{id}")
    Integer queryCountByCatId(Integer id);

    @AutoFill(OperationType.INSERT)
    void addSetmeal(Setmeal setmeal);

    Page<SetmealVO> queryByForm(SetmealPageQueryDTO setmealPageQueryDTO);

    @AutoFill(OperationType.UPDATE)
    void update(Setmeal setmeal);

    @Select("select s.*,c.name categoryName from setmeal s join category c on c.id = s.category_id where s.id = #{id}")
    SetmealVO queryById(Long id);

    void delete(List<Long> ids);

    List<Setmeal> queryByIds(List<Long> ids);

    List<Setmeal> queryByCatId(Setmeal setmeal);

    @Select("select * from setmeal where status = #{status}")
    List<Setmeal> queryByStatus(Integer status);
}
