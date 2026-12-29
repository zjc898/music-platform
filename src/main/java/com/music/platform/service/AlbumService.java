package com.music.platform.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.music.platform.common.PageResult;
import com.music.platform.dto.AlbumDTO;
import com.music.platform.entity.Album;
import com.music.platform.vo.AlbumVO;

import java.util.List;

public interface AlbumService extends IService<Album> {

    PageResult<AlbumVO> pageAlbums(long page, long size, String keyword, Long artistId);

    /** 公开接口：只返回状态为 ON 的专辑 */
    List<AlbumVO> listByArtist(Long artistId);

    AlbumVO getAlbum(Long id);

    AlbumVO create(AlbumDTO albumDTO);

    AlbumVO update(Long id, AlbumDTO albumDTO);

    void delete(Long id);

    // ==================== 音乐人端 ====================

    PageResult<AlbumVO> pageByArtist(Long artistId, long page, long size);

    AlbumVO createForArtist(Long artistId, AlbumDTO albumDTO);

    AlbumVO updateForArtist(Long id, Long artistId, AlbumDTO albumDTO);

    /** 删除自己的专辑：专辑内歌曲仅移出专辑（album_id 置空），不删除歌曲 */
    void deleteForArtist(Long id, Long artistId);
}
