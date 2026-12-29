package com.music.platform.vo;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class RatingVO {

    private Long songId;

    private Integer score;

    private Double averageScore;

    private Long ratingCount;
}
