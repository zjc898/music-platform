package com.music.platform.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class PlaylistDTO {

    @NotBlank(message = "歌单名称不能为空")
    @Size(max = 100, message = "歌单名称长度不能超过 100 个字符")
    private String name;

    @Size(max = 255, message = "歌单简介长度不能超过 255 个字符")
    private String description;

    @Size(max = 255, message = "封面地址长度不能超过 255 个字符")
    private String coverUrl;

    /** 是否公开：0 私有 / 1 公开，创建时默认 1，修改时为空表示不变 */
    @Min(value = 0, message = "isPublic 只能是 0 或 1")
    @Max(value = 1, message = "isPublic 只能是 0 或 1")
    private Integer isPublic;
}
