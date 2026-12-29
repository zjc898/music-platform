package com.music.platform.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDate;

@Data
public class AlbumDTO {

    @NotBlank(message = "专辑名不能为空")
    @Size(max = 100, message = "专辑名长度不能超过 100 个字符")
    private String title;

    /** 管理员接口可指定歌手；音乐人接口忽略该字段，强制为本人歌手档案 */
    private Long artistId;

    @Size(max = 255, message = "封面地址长度不能超过 255 个字符")
    private String coverUrl;

    @Size(max = 500, message = "专辑简介长度不能超过 500 个字符")
    private String description;

    private LocalDate releaseDate;
}
