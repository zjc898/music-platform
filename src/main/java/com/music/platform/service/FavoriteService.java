package com.music.platform.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.music.platform.common.PageResult;
import com.music.platform.entity.Favorite;
import com.music.platform.vo.FavoriteIdsVO;
import com.music.platform.vo.FavoriteVO;

public interface FavoriteService extends IService<Favorite> {

    /** 收藏：targetType 为 SONG / ARTIST / ALBUM */
    void add(String targetType, Long targetId);

    /** 取消收藏 */
    void remove(String targetType, Long targetId);

    /** 是否已收藏 */
    boolean check(String targetType, Long targetId);

    /** 当前用户各类收藏的 ID 集合 */
    FavoriteIdsVO listMyIds();

    /** 分页查询我的收藏；targetType 为空时返回全部类型 */
    PageResult<FavoriteVO> pageMine(long page, long size, String targetType);
}
