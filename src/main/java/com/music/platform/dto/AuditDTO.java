package com.music.platform.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 通用审核参数（音乐人认证申请 / 歌曲作品通用）
 */
@Data
public class AuditDTO {

    /** 是否通过：true 通过 / false 驳回 */
    @NotNull(message = "审核结果不能为空")
    private Boolean pass;

    /** 驳回原因（pass=false 时必填） */
    @Size(max = 255, message = "驳回原因长度不能超过255个字符")
    private String reason;
}
