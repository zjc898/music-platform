package com.music.platform.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class BannerDTO {

    @Size(max = 100, message = "标题长度不能超过 100 个字符")
    private String title;

    @NotBlank(message = "图片地址不能为空")
    @Size(max = 255, message = "图片地址长度不能超过 255 个字符")
    private String imageUrl;

    /** NONE / SONG / URL，留空默认 NONE */
    private String linkType;

    /** linkType = SONG 时必填 */
    private Long linkId;

    /** linkType = URL 时必填 */
    @Size(max = 255, message = "外部链接长度不能超过 255 个字符")
    private String linkUrl;

    private Integer sort;

    /** ON / OFF，留空默认 ON */
    private String status;
}
