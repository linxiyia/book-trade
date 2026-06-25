package com.campus.booktrade.controller.admin;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.booktrade.common.BizException;
import com.campus.booktrade.common.Result;
import com.campus.booktrade.dto.RegisterDTO;
import com.campus.booktrade.dto.StatusDTO;
import com.campus.booktrade.entity.User;
import com.campus.booktrade.mapper.UserMapper;
import com.campus.booktrade.service.UserService;
import com.campus.booktrade.vo.PageResult;
import com.campus.booktrade.vo.UserVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin/users")
public class AdminUserController {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private UserService userService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @GetMapping
    public Result<PageResult<UserVO>> list(@RequestParam(required = false) String username,
                                            @RequestParam(required = false) Integer role,
                                            @RequestParam(required = false) Integer status,
                                            @RequestParam(defaultValue = "1") Integer page,
                                            @RequestParam(defaultValue = "20") Integer size) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        if (username != null && !username.isEmpty()) {
            wrapper.like(User::getUsername, username);
        }
        if (role != null) {
            wrapper.eq(User::getRole, role);
        }
        if (status != null) {
            wrapper.eq(User::getStatus, status);
        }
        wrapper.orderByDesc(User::getCreateTime);
        Page<User> p = new Page<>(page, size);
        userMapper.selectPage(p, wrapper);
        List<UserVO> records = p.getRecords().stream().map(u -> UserVO.builder()
                .id(u.getId())
                .username(u.getUsername())
                .nickname(u.getNickname())
                .avatar(u.getAvatar())
                .phone(u.getPhone())
                .email(u.getEmail())
                .role(u.getRole())
                .status(u.getStatus())
                .build()
        ).collect(Collectors.toList());
        return Result.ok(PageResult.of(p, records));
    }

    @PutMapping("/{id}/status")
    public Result<?> updateStatus(@PathVariable Long id, @Valid @RequestBody StatusDTO dto) {
        User user = userService.getById(id);
        if (user == null) {
            throw new BizException("用户不存在");
        }
        if (user.getRole() == 1) {
            throw new BizException("不能封禁管理员账号");
        }
        user.setStatus(dto.getStatus());
        userMapper.updateById(user);
        return Result.ok();
    }

    @PostMapping
    public Result<?> createAdmin(@Valid @RequestBody RegisterDTO dto) {
        User exist = userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getUsername, dto.getUsername()));
        if (exist != null) {
            throw new BizException("用户名已存在");
        }
        User user = new User();
        user.setUsername(dto.getUsername());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setNickname(dto.getNickname() != null ? dto.getNickname() : dto.getUsername());
        user.setRole(1); // admin
        user.setStatus(1);
        userMapper.insert(user);
        return Result.ok("管理员创建成功");
    }
}
