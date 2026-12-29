package com.music.platform.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("play_record")
public class PlayRecord {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 游客为 null */
    private Long userId;

    private Long songId;

    /** 本次播放时长（秒） */
    private Integer playDuration;

    /** 是否已计入播放量：0 否 / 1 是（播放超 30 秒） */
    private Integer counted;

    private String ip;

    private LocalDateTime createdAt;
}
