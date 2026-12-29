package com.music.platform.dto;

import jakarta.validation.constraints.Min;
import lombok.Data;

/**
 * 播放上报参数：播放满 30 秒后前端上报 playDuration，后端才计入播放量
 */
@Data
public class PlayDTO {

    /** 本次播放时长（秒） */
    @Min(value = 0, message = "播放时长不能为负数")
    private Integer playDuration;
}
