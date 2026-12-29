package com.music.platform.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

@Data
public class SongDTO {

    @NotBlank(message = "歌名不能为空")
    @Size(max = 100, message = "歌名长度不能超过 100 个字符")
    private String title;

    /** 管理员接口可指定歌手；音乐人接口忽略该字段，强制为本人歌手档案 */
    private Long artistId;

    private Long albumId;

    /** 分类ID（优先使用；不传时按 genre 名称匹配已有分类） */
    private Long categoryId;

    /** 旧版流派文本，保留兼容 */
    @Size(max = 50, message = "流派长度不能超过 50 个字符")
    private String genre;

    @Min(value = 0, message = "时长不能小于 0")
    private Integer duration;

    @NotBlank(message = "音频文件地址不能为空，请先上传音频")
    @Size(max = 255, message = "音频地址长度不能超过 255 个字符")
    private String fileUrl;

    @Size(max = 255, message = "封面地址长度不能超过 255 个字符")
    private String coverUrl;

    private String lyrics;

    /** 是否授权下载：0 否 / 1 是，默认 0 */
    @Min(value = 0, message = "isDownloadable 只能是 0 或 1")
    @Max(value = 1, message = "isDownloadable 只能是 0 或 1")
    private Integer isDownloadable;

    /** 标签ID列表（全量覆盖） */
    private List<Long> tagIds;
}
