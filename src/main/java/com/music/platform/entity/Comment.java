package com.music.platform.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("comment")
public class Comment {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private Long songId;

    /** 父评论ID（0 表示顶级评论，回复只会挂到顶级评论下） */
    private Long parentId;

    private String content;

    /** PENDING / APPROVED / REJECTED */
    private String status;

    private Integer likeCount;

    private LocalDateTime createdAt;
}
