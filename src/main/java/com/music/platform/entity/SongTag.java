package com.music.platform.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("song_tag")
public class SongTag {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long songId;

    private Long tagId;
}
