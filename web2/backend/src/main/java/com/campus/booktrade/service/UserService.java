package com.campus.booktrade.service;

import com.campus.booktrade.dto.*;
import com.campus.booktrade.entity.User;
import com.campus.booktrade.vo.*;

public interface UserService {
    LoginVO login(LoginDTO dto);
    void register(RegisterDTO dto);
    UserVO getCurrentUser(Long userId);
    UserVO updateProfile(Long userId, UserVO vo);
    void changePassword(Long userId, PasswordUpdateDTO dto);
    User getById(Long id);
}
