package com.music.platform.vo;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class CommentLikeVO {

    private Long commentId;

    /** 本次操作后是否处于已点赞状态 */
    private Boolean liked;

    private Integer likeCount;
}
