package com.sky.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.github.pagehelper.Page;
import com.sky.ano.AutoFill;
import com.sky.entity.AddressBook;
import com.sky.entity.Category;
import com.sky.enumeration.OperationType;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

@Mapper
public interface CategoryMapper extends BaseMapper<Category> {
    Page<Category> pageQuery(String name, Integer type);
    @AutoFill(value = OperationType.UPDATE)
    void update(Category cat);
    @AutoFill(value = OperationType.INSERT)
    @Insert("insert into category(type, name, sort, status, create_time, update_time, create_user, update_user) VALUES " +
            "(#{type},#{name},#{sort},#{status},#{createTime}, #{updateTime}, #{createUser}, #{updateUser})")
    int insert(Category cat);
    List<Category> queryByType(Integer type);
    @Delete("delete from category where id = #{id}")
    void deleteById(Integer id);
}
