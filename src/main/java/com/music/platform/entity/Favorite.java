package com.music.platform.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("favorite")
public class Favorite {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    /** 收藏目标类型：SONG / ARTIST / ALBUM */
    private String targetType;

    /** 收藏目标ID（歌曲ID / 歌手ID / 专辑ID） */
    private Long targetId;

    private LocalDateTime createdAt;
}
