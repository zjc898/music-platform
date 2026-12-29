package com.music.platform.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 音乐人认证申请参数
 */
@Data
public class MusicianApplyDTO {

    /** 艺名（音乐人名称） */
    @NotBlank(message = "艺名不能为空")
    @Size(max = 100, message = "艺名长度不能超过100个字符")
    private String artistName;

    @Size(max = 50, message = "真实姓名长度不能超过50个字符")
    private String realName;

    @Size(max = 500, message = "简介长度不能超过500个字符")
    private String intro;

    /** 证明材料地址（可先通过 /api/user/files/upload?type=image 上传获得） */
    @Size(max = 255, message = "证明材料地址过长")
    private String proofUrl;
}
