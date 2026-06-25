package com.campus.booktrade.controller;

import com.campus.booktrade.common.CurrentUser;
import com.campus.booktrade.common.Result;
import com.campus.booktrade.dto.LoginDTO;
import com.campus.booktrade.dto.RegisterDTO;
import com.campus.booktrade.service.UserService;
import com.campus.booktrade.vo.LoginVO;
import com.campus.booktrade.vo.UserVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private UserService userService;

    @PostMapping("/register")
    public Result<?> register(@Valid @RequestBody RegisterDTO dto) {
        userService.register(dto);
        return Result.ok("注册成功");
    }

    @PostMapping("/login")
    public Result<LoginVO> login(@Valid @RequestBody LoginDTO dto) {
        return Result.ok(userService.login(dto));
    }

    @GetMapping("/info")
    public Result<UserVO> info(@CurrentUser Long userId) {
        return Result.ok(userService.getCurrentUser(userId));
    }
}
