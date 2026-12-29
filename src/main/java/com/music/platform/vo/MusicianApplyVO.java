package com.music.platform.vo;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class MusicianApplyVO {

    private Long id;

    private Long userId;

    private String username;

    private String nickname;

    private String artistName;

    private String realName;

    private String intro;

    private String proofUrl;

    /** PENDING / APPROVED / REJECTED */
    private String status;

    private String rejectReason;

    private Long reviewedBy;

    private String reviewerName;

    private LocalDateTime reviewedAt;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
