package com.music.platform.vo;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class FavoriteIdsVO {

    private List<Long> songIds;

    private List<Long> artistIds;

    private List<Long> albumIds;
}
