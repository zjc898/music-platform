package com.music.platform.vo;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class PlaylistDetailVO {

    private Long id;

    private Long userId;

    private String ownerName;

    private String name;

    private String description;

    private String coverUrl;

    /** 0 私有 / 1 公开 */
    private Integer isPublic;

    private Long songCount;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    private List<SongVO> songs;
}
