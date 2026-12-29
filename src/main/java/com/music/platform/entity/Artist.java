package com.music.platform.entity;

import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("artist")
public class Artist {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 关联的用户账号ID（管理员直接录入的歌手为空） */
    private Long userId;

    private String name;

    private String avatar;

    private String intro;

    /** ACTIVE / DISABLED */
    private String status;

    private LocalDateTime createdAt;

    @TableField(updateStrategy = FieldStrategy.NEVER)

    private LocalDateTime updatedAt;
}
