package com.campus.booktrade.service;

import com.campus.booktrade.entity.Address;
import java.util.List;

public interface AddressService {
    List<Address> list(Long userId);
    void create(Long userId, Address address);
    void update(Long userId, Long addressId, Address address);
    void delete(Long userId, Long addressId);
    void setDefault(Long userId, Long addressId);
}
