package com.sky.service.impl;

import com.sky.context.BaseContext;
import com.sky.entity.AddressBook;
import com.sky.exception.AddressBookBusinessException;
import com.sky.mapper.AddressBookMapper;
import com.sky.service.AddressBookService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AddressBookServiceImpl implements AddressBookService {

    @Autowired
    private AddressBookMapper addressBookMapper;

    @Override
    @Transactional
    public void save(AddressBook addressBook) {
        Long userId = BaseContext.getCurrentId();
        addressBook.setUserId(userId); // 忽略请求体里的 userId

        // 该用户还没有任何地址 → 强制默认
        List<AddressBook> exist = addressBookMapper.list(
                AddressBook.builder().userId(userId).build()
        );
        if (exist == null || exist.isEmpty()) {
            addressBook.setIsDefault(1);
        }
        if (addressBook.getIsDefault() == null) {
            addressBook.setIsDefault(0);
        }

        // 要设为默认时，先清掉旧默认
        if (Integer.valueOf(1).equals(addressBook.getIsDefault())) {
            addressBookMapper.updateIsDefaultByUserId(userId);
        }

        addressBookMapper.insert(addressBook);
    }

    @Override
    public List<AddressBook> list() {
        return addressBookMapper.list(
                AddressBook.builder().userId(BaseContext.getCurrentId()).build()
        );
    }

    @Override
    public AddressBook getDefault() {
        List<AddressBook> list = addressBookMapper.list(
                AddressBook.builder()
                        .userId(BaseContext.getCurrentId())
                        .isDefault(1)
                        .build()
        );
        if (list == null || list.isEmpty()) {
            return null;
        }
        return list.get(0);
    }

    @Override
    public AddressBook getById(Long id) {
        AddressBook addressBook = addressBookMapper.getById(
                AddressBook.builder()
                        .id(id)
                        .userId(BaseContext.getCurrentId())
                        .build()
        );
        if (addressBook == null) {
            throw new AddressBookBusinessException("地址不存在");
        }
        return addressBook;
    }

    @Override
    @Transactional
    public void update(AddressBook addressBook) {
        addressBook.setUserId(BaseContext.getCurrentId());

        if (Integer.valueOf(1).equals(addressBook.getIsDefault())) {
            addressBookMapper.updateIsDefaultByUserId(addressBook.getUserId());
        }

        int rows = addressBookMapper.update(addressBook);
        if (rows == 0) {
            throw new AddressBookBusinessException("地址不存在");
        }
    }

    @Override
    @Transactional
    public void setDefault(AddressBook addressBook) {
        Long userId = BaseContext.getCurrentId();

        // 1. 该用户全部改为非默认
        addressBookMapper.updateIsDefaultByUserId(userId);

        // 2. 指定 id 设为默认（必须属于当前用户）
        AddressBook update = AddressBook.builder()
                .id(addressBook.getId())
                .userId(userId)
                .isDefault(1)
                .build();
        int rows = addressBookMapper.update(update);
        if (rows == 0) {
            throw new AddressBookBusinessException("地址不存在");
        }
    }

    @Override
    public void deleteById(Long id) {
        int rows = addressBookMapper.deleteById(
                AddressBook.builder()
                        .id(id)
                        .userId(BaseContext.getCurrentId())
                        .build()
        );
        if (rows == 0) {
            throw new AddressBookBusinessException("地址不存在");
        }
    }
}