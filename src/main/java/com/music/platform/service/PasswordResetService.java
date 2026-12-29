package com.music.platform.service;

import com.music.platform.dto.PasswordResetCodeDTO;
import com.music.platform.dto.PasswordResetDTO;
import com.music.platform.vo.PasswordResetVO;

public interface PasswordResetService {

    /** 第一步：校验用户名与图形验证码，生成 6 位重置码（演示模式直接返回） */
    PasswordResetVO requestResetCode(PasswordResetCodeDTO dto);

    /** 第二步：凭重置码设置新密码 */
    void resetPassword(PasswordResetDTO dto);
}
