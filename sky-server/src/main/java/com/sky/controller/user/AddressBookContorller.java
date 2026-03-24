package com.sky.controller.user;

import com.sky.constant.MessageConstant;
import com.sky.entity.AddressBook;
import com.sky.result.Result;
import com.sky.service.AddressBookService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RequestMapping("/user/addressBook")
@RestController
@Api(tags = "C端-地址簿接口")
public class AddressBookContorller {

    @Autowired
    private AddressBookService addressBookService;

    @PostMapping
    @ApiOperation("新增地址")
    public Result add(@RequestBody AddressBook addressBook){
        addressBookService.addAddress(addressBook);
        return Result.success();
    }

    @GetMapping("/list")
    @ApiOperation("查询当前用户所有地址")
    public Result list(){
        List<AddressBook> res =addressBookService.list();
        return Result.success(res);
    }

    @GetMapping("/default")
    @ApiOperation("查询默认地址")
    public Result queryDefault(){
        AddressBook res = addressBookService.queryDefault();
        if(res != null)
        return Result.success(res);
        else return Result.error(MessageConstant.CANNOT_FIND_DEFAULT_ADDRESS);
    }

    @GetMapping("/{id}")
    @ApiOperation("根据id查询地址")
    public Result queryById(@PathVariable Long id){
        AddressBook res = addressBookService.queryById(id);
        return Result.success(res);
    }

    @DeleteMapping
    @ApiOperation("根据id删除地址")
    public Result deleteById(Long id) throws Exception {
        addressBookService.deleteById(id);
        return Result.success();
    }

    @PutMapping("/default")
    @ApiOperation("设置默认地址")
    public Result setDefault(@RequestBody AddressBook addressBook){
        addressBookService.setDefaultById(addressBook.getId());
        return Result.success();
    }

    @PutMapping
    @ApiOperation("修改地址")
    public Result update(@RequestBody AddressBook addressBook){
        addressBookService.update(addressBook);
        return Result.success();
    }




}
