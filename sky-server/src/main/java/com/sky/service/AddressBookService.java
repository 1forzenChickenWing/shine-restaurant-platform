package com.sky.service;

import com.sky.entity.AddressBook;

import java.util.List;

public interface AddressBookService {
    void addAddress(AddressBook addressBook);

    List<AddressBook> list();

    AddressBook queryDefault();

    AddressBook queryById(Long id);

    void deleteById(Long id) throws Exception;

    void setDefaultById(Long id);

    void update(AddressBook addressBook);
}
