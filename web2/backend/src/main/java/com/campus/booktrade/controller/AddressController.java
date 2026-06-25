package com.campus.booktrade.controller;

import com.campus.booktrade.common.CurrentUser;
import com.campus.booktrade.common.Result;
import com.campus.booktrade.entity.Address;
import com.campus.booktrade.service.AddressService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/addresses")
public class AddressController {

    @Autowired
    private AddressService addressService;

    @GetMapping
    public Result<List<Address>> list(@CurrentUser Long userId) {
        return Result.ok(addressService.list(userId));
    }

    @PostMapping
    public Result<?> create(@CurrentUser Long userId, @RequestBody Address address) {
        addressService.create(userId, address);
        return Result.ok();
    }

    @PutMapping("/{id}")
    public Result<?> update(@CurrentUser Long userId, @PathVariable Long id, @RequestBody Address address) {
        addressService.update(userId, id, address);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(@CurrentUser Long userId, @PathVariable Long id) {
        addressService.delete(userId, id);
        return Result.ok();
    }

    @PutMapping("/{id}/default")
    public Result<?> setDefault(@CurrentUser Long userId, @PathVariable Long id) {
        addressService.setDefault(userId, id);
        return Result.ok();
    }
}
