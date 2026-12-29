package com.music.platform.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.music.platform.common.PageResult;
import com.music.platform.dto.ChangePasswordDTO;
import com.music.platform.dto.LoginDTO;
import com.music.platform.dto.RegisterDTO;
import com.music.platform.dto.UpdateProfileDTO;
import com.music.platform.entity.User;
import com.music.platform.vo.LoginVO;
import com.music.platform.vo.UserVO;

public interface UserService extends IService<User> {

    LoginVO login(LoginDTO loginDTO);

    /** 一键游客登录：无需账号密码与验证码，返回内置游客账号（角色 GUEST）的令牌 */
    LoginVO guestLogin();

    UserVO register(RegisterDTO registerDTO);

    UserVO getCurrentUser();

    UserVO updateProfile(UpdateProfileDTO updateProfileDTO);

    void changePassword(ChangePasswordDTO changePasswordDTO);

    PageResult<UserVO> pageForAdmin(long page, long size, String keyword, String role, String status);

    void updateStatus(Long id, String status);
}
