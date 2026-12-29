package com.music.platform.vo;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
public class AlbumVO {

    private Long id;

    private String title;

    private Long artistId;

    private String artistName;

    private String coverUrl;

    private String description;

    private LocalDate releaseDate;

    /** ON / OFF */
    private String status;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
