package com.music.platform.vo;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class SongVO {

    private Long id;

    private String title;

    private Long artistId;

    private String artistName;

    private Long albumId;

    private String albumName;

    private Long categoryId;

    private String categoryName;

    /** 旧版流派文本（兼容字段，值与 categoryName 一致） */
    private String genre;

    private Integer duration;

    private String fileUrl;

    private String fileMd5;

    private Long fileSize;

    private String coverUrl;

    private String lyrics;

    /** 是否授权下载：0 否 / 1 是 */
    private Integer isDownloadable;

    private Long playCount;

    private Long downloadCount;

    private Double averageScore;

    private Long ratingCount;

    private List<TagVO> tags;

    /** PENDING / ON / REJECTED / OFF */
    private String status;

    private String rejectReason;

    private Long uploaderId;

    private String uploaderName;

    private Long auditedBy;

    private LocalDateTime auditedAt;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
