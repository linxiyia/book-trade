package com.campus.booktrade.controller;

import com.campus.booktrade.common.CurrentUser;
import com.campus.booktrade.common.Result;
import com.campus.booktrade.dto.PasswordUpdateDTO;
import com.campus.booktrade.service.UserService;
import com.campus.booktrade.vo.UserVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@RestController
@RequestMapping("/api/users")
public class UserController {

    @Autowired
    private UserService userService;

    @GetMapping("/me")
    public Result<UserVO> profile(@CurrentUser Long userId) {
        return Result.ok(userService.getCurrentUser(userId));
    }

    @PutMapping("/me")
    public Result<UserVO> updateProfile(@CurrentUser Long userId, @RequestBody UserVO vo) {
        return Result.ok(userService.updateProfile(userId, vo));
    }

    @PutMapping("/me/password")
    public Result<?> changePassword(@CurrentUser Long userId, @Valid @RequestBody PasswordUpdateDTO dto) {
        userService.changePassword(userId, dto);
        return Result.ok("密码修改成功");
    }
}
