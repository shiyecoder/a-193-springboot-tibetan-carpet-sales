package com.carpet.service;

import com.carpet.common.Result;
import com.carpet.entity.Address;
import java.util.List;

/**
 * 收货地址服务接口
 */
public interface AddressService {
    /** 获取用户地址列表 */
    Result<List<Address>> getAddressList(Long userId);
    /** 添加地址 */
    Result<?> addAddress(Address address);
    /** 更新地址 */
    Result<?> updateAddress(Address address);
    /** 删除地址 */
    Result<?> deleteAddress(Long id);
    /** 设为默认地址 */
    Result<?> setDefault(Long userId, Long addressId);
}
