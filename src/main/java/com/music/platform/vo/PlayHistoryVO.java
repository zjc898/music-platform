package com.music.platform.vo;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class PlayHistoryVO {

    private SongVO song;

    private LocalDateTime lastPlayedAt;

    private Long playTimes;
}
