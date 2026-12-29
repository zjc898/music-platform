package com.music.platform.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ArtistDTO {

    @NotBlank(message = "歌手名不能为空")
    @Size(max = 100, message = "歌手名长度不能超过 100 个字符")
    private String name;

    @Size(max = 255, message = "头像地址长度不能超过 255 个字符")
    private String avatar;

    @Size(max = 500, message = "简介长度不能超过 500 个字符")
    private String intro;
}
