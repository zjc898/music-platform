package com.music.platform.entity;

import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("album")
public class Album {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String title;

    private Long artistId;

    private String coverUrl;

    private String description;

    private LocalDate releaseDate;

    /** ON / OFF */
    private String status;

    private LocalDateTime createdAt;

    @TableField(updateStrategy = FieldStrategy.NEVER)

    private LocalDateTime updatedAt;
}
