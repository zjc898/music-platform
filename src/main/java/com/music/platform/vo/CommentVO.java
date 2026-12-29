package com.music.platform.vo;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class CommentVO {

    private Long id;

    private Long userId;

    private String username;

    private String nickname;

    private String avatar;

    private Long songId;

    private String songTitle;

    /** 父评论ID（0 表示顶级评论） */
    private Long parentId;

    private String content;

    /** PENDING / APPROVED / REJECTED */
    private String status;

    private Integer likeCount;

    /** 当前登录用户是否已点赞（未登录为 false） */
    private Boolean likedByMe;

    /** 顶级评论下的回复列表（仅公开评论分页接口填充） */
    private List<CommentVO> replies;

    private LocalDateTime createdAt;
}
