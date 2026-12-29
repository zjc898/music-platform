package com.music.platform.entity;

import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("musician_apply")
public class MusicianApply {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private String artistName;

    private String realName;

    private String intro;

    private String proofUrl;

    /** PENDING / APPROVED / REJECTED */
    private String status;

    private String rejectReason;

    private Long reviewedBy;

    private LocalDateTime reviewedAt;

    private LocalDateTime createdAt;

    @TableField(updateStrategy = FieldStrategy.NEVER)

    private LocalDateTime updatedAt;
}
