package com.music.platform.vo;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class LoginVO {

    private String token;

    private String tokenType;

    private long expiresIn;

    private Long userId;

    private String username;

    private String nickname;

    private String avatar;

    private String role;
}
