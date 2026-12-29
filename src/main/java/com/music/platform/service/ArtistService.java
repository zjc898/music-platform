package com.music.platform.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.music.platform.common.PageResult;
import com.music.platform.dto.ArtistDTO;
import com.music.platform.entity.Artist;

import java.util.List;

public interface ArtistService extends IService<Artist> {

    PageResult<Artist> pageArtists(long page, long size, String keyword);

    /** 公开接口：只返回启用中的歌手 */
    List<Artist> listAll();

    Artist create(ArtistDTO artistDTO);

    Artist update(Long id, ArtistDTO artistDTO);

    void delete(Long id);

    /** 按绑定账号查询歌手档案（未认证返回 null） */
    Artist getByUserId(Long userId);
}
