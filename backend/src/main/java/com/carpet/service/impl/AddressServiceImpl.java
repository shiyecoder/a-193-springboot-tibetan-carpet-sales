package com.carpet.service.impl;

import com.carpet.common.Result;
import com.carpet.entity.Address;
import com.carpet.mapper.AddressMapper;
import com.carpet.service.AddressService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 收货地址服务实现类
 */
@Service
public class AddressServiceImpl implements AddressService {

    @Autowired
    private AddressMapper addressMapper;

    @Override
    public Result<List<Address>> getAddressList(Long userId) {
        List<Address> list = addressMapper.findByUserId(userId);
        return Result.success(list);
    }

    @Override
    @Transactional
    public Result<?> addAddress(Address address) {
        // 如果设为默认，先将其他地址取消默认
        if (address.getIsDefault() != null && address.getIsDefault() == 1) {
            addressMapper.cancelDefault(address.getUserId());
        }
        addressMapper.insert(address);
        return Result.success("地址添加成功");
    }

    @Override
    @Transactional
    public Result<?> updateAddress(Address address) {
        if (address.getIsDefault() != null && address.getIsDefault() == 1) {
            addressMapper.cancelDefault(address.getUserId());
        }
        addressMapper.update(address);
        return Result.success("地址更新成功");
    }

    @Override
    public Result<?> deleteAddress(Long id) {
        addressMapper.deleteById(id);
        return Result.success("地址删除成功");
    }

    @Override
    @Transactional
    public Result<?> setDefault(Long userId, Long addressId) {
        addressMapper.cancelDefault(userId);
        Address address = new Address();
        address.setId(addressId);
        address.setIsDefault(1);
        addressMapper.update(address);
        return Result.success("默认地址设置成功");
    }
}
