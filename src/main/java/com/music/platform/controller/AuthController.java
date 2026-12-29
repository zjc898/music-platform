package com.music.platform.controller;

import com.music.platform.common.Result;
import com.music.platform.dto.LoginDTO;
import com.music.platform.dto.PasswordResetCodeDTO;
import com.music.platform.dto.PasswordResetDTO;
import com.music.platform.dto.RegisterDTO;
import com.music.platform.service.CaptchaService;
import com.music.platform.service.PasswordResetService;
import com.music.platform.service.UserService;
import com.music.platform.vo.CaptchaVO;
import com.music.platform.vo.LoginVO;
import com.music.platform.vo.PasswordResetVO;
import com.music.platform.vo.UserVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;
    private final CaptchaService captchaService;
    private final PasswordResetService passwordResetService;

    @GetMapping("/captcha")
    public Result<CaptchaVO> captcha() {
        return Result.success(captchaService.generate());
    }

    @PostMapping("/login")
    public Result<LoginVO> login(@RequestBody @Valid LoginDTO loginDTO) {
        return Result.success(userService.login(loginDTO));
    }

    @PostMapping("/register")
    public Result<UserVO> register(@RequestBody @Valid RegisterDTO registerDTO) {
        return Result.success(userService.register(registerDTO));
    }

    /** 一键游客登录：无需账号密码与验证码，仅可浏览与试听 */
    @PostMapping("/guest")
    public Result<LoginVO> guest() {
        return Result.success(userService.guestLogin());
    }

    /** 忘记密码 - 第一步：凭用户名 + 图形验证码获取重置码（演示模式直接返回） */
    @PostMapping("/password/reset-code")
    public Result<PasswordResetVO> sendResetCode(@RequestBody @Valid PasswordResetCodeDTO dto) {
        return Result.success(passwordResetService.requestResetCode(dto));
    }

    /** 忘记密码 - 第二步：凭重置码设置新密码 */
    @PostMapping("/password/reset")
    public Result<Void> resetPassword(@RequestBody @Valid PasswordResetDTO dto) {
        passwordResetService.resetPassword(dto);
        return Result.success();
    }

    @GetMapping("/me")
    public Result<UserVO> me() {
        return Result.success(userService.getCurrentUser());
    }
}
