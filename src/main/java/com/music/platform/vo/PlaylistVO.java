package com.music.platform.vo;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class PlaylistVO {

    private Long id;

    private Long userId;

    /** 歌单创建者展示名（昵称优先） */
    private String ownerName;

    private String name;

    private String description;

    private String coverUrl;

    /** 0 私有 / 1 公开 */
    private Integer isPublic;

    private Long songCount;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
