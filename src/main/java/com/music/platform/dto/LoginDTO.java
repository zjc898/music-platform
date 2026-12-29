package com.music.platform.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class LoginDTO {

    @NotBlank(message = "用户名不能为空")
    @Size(max = 50, message = "用户名长度不能超过 50 个字符")
    private String username;

    @NotBlank(message = "密码不能为空")
    @Size(max = 100, message = "密码长度不能超过 100 个字符")
    private String password;

    @NotBlank(message = "验证码标识不能为空")
    @Size(max = 64, message = "验证码标识格式不正确")
    private String captchaId;

    @NotBlank(message = "验证码不能为空")
    @Size(max = 10, message = "验证码长度不能超过 10 个字符")
    private String captchaCode;
}
