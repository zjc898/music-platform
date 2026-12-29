package com.music.platform.entity;

import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("banner")
public class Banner {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String title;

    private String imageUrl;

    /** NONE（不跳转）/ SONG（歌曲详情）/ URL（外部链接） */
    private String linkType;

    /** linkType = SONG 时关联的歌曲 ID */
    private Long linkId;

    /** linkType = URL 时使用的外部链接 */
    private String linkUrl;

    /** 排序值，越小越靠前 */
    private Integer sort;

    /** ON / OFF */
    private String status;

    private LocalDateTime createdAt;

    @TableField(updateStrategy = FieldStrategy.NEVER)
    private LocalDateTime updatedAt;
}
