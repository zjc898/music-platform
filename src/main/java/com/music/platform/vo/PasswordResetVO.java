package com.music.platform.vo;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class PasswordResetVO {

    private String username;

    /** 演示模式：直接返回 6 位重置码（生产环境应通过邮件 / 短信下发） */
    private String demoCode;

    /** 重置码有效期（秒） */
    private long expireSeconds;

    /** 脱敏后的绑定邮箱，如 u***@example.com */
    private String maskedEmail;
}
