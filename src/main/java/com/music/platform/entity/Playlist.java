package com.music.platform.entity;

import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("playlist")
public class Playlist {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private String name;

    private String description;

    private String coverUrl;

    /** 是否公开：0 私有 / 1 公开 */
    private Integer isPublic;

    private LocalDateTime createdAt;

    @TableField(updateStrategy = FieldStrategy.NEVER)

    private LocalDateTime updatedAt;
}
