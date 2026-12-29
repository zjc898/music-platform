package com.music.platform.entity;

import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("song")
public class Song {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String title;

    private Long artistId;

    private Long albumId;

    private Long categoryId;

    /** 旧版流派文本（兼容保留，新代码使用 categoryId） */
    private String genre;

    private Integer duration;

    private String fileUrl;

    private String fileMd5;

    private Long fileSize;

    private String coverUrl;

    private String lyrics;

    private Integer isDownloadable;

    private Long playCount;

    private Long downloadCount;

    /** PENDING / ON / REJECTED / OFF */
    private String status;

    private String rejectReason;

    private Long uploaderId;

    private Long auditedBy;

    private LocalDateTime auditedAt;

    private LocalDateTime createdAt;

    @TableField(updateStrategy = FieldStrategy.NEVER)

    private LocalDateTime updatedAt;
}
