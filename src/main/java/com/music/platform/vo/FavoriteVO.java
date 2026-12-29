package com.music.platform.vo;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class FavoriteVO {

    private Long id;

    /** SONG / ARTIST / ALBUM */
    private String targetType;

    private Long targetId;

    private LocalDateTime createdAt;

    /** targetType = SONG 时返回 */
    private SongVO song;

    /** targetType = ARTIST 时返回 */
    private ArtistVO artist;

    /** targetType = ALBUM 时返回 */
    private AlbumVO album;
}
