package com.sky.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.sky.entity.AddressBook;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface AddressBookMapper extends BaseMapper<AddressBook>{
    @Select("select * from address_book where id = #{id}")
    AddressBook queryById(Long id);
    @Delete("delete from address_book where id = #{id}")
    void delete(Long id);
    void update(AddressBook id);

    List<AddressBook> list(AddressBook addressBook);
}
