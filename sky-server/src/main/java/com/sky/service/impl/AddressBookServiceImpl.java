package com.sky.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sky.constant.MessageConstant;
import com.sky.context.BaseContext;
import com.sky.entity.AddressBook;
import com.sky.handler.exception.DeletionNotAllowedException;
import com.sky.mapper.AddressBookMapper;
import com.sky.result.Result;
import com.sky.service.AddressBookService;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.bridge.Message;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
public class AddressBookServiceImpl extends ServiceImpl<AddressBookMapper,AddressBook> implements AddressBookService {

    @Autowired
    private AddressBookMapper addressBookMapper;

    @Override
    public void addAddress(AddressBook addressBook) {
        addressBook.setUserId(BaseContext.getCurrentId());
        addressBook.setIsDefault(0);
        addressBookMapper.insert(addressBook);
    }

    @Override
    public List<AddressBook> list() {
        AddressBook addressBook = new AddressBook().builder()
                        .userId(BaseContext.getCurrentId())
                        .build();
        return addressBookMapper.list(addressBook);
    }

    @Override
    public AddressBook queryDefault() {
        AddressBook addressBook = new AddressBook().builder()
                        .userId(BaseContext.getCurrentId())
                        .isDefault(1)
                        .build();
        List<AddressBook> list = addressBookMapper.list(addressBook);
        if(list != null && list.size() == 1)
            return list.get(0);
        else return null;
    }

    @Override
    public AddressBook queryById(Long id) {
        return addressBookMapper.queryById(id);
    }

    @Override
    public void deleteById(Long id) throws Exception {
        if(addressBookMapper.queryById(id).getIsDefault() == 1)
            throw new DeletionNotAllowedException(MessageConstant.DELETE_ADDRESS_FAILED);
        addressBookMapper.delete(id);
    }

    @Override
    public void setDefaultById(Long id) {
        AddressBook addressBook = new AddressBook().builder()
                        .userId(BaseContext.getCurrentId())
                        .isDefault(0)
                        .build();
        addressBookMapper.update(addressBook);
        addressBook.setId(id);
        addressBook.setIsDefault(1);
        addressBookMapper.update(addressBook);
    }

    @Override
    public void update(AddressBook addressBook) {
        addressBook.setUserId(BaseContext.getCurrentId());
        addressBookMapper.update(addressBook);
    }
}
