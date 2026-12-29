package com.music.platform.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.music.platform.common.PageResult;
import com.music.platform.dto.PlaylistDTO;
import com.music.platform.entity.Playlist;
import com.music.platform.vo.PlaylistDetailVO;
import com.music.platform.vo.PlaylistVO;

import java.util.List;

public interface PlaylistService extends IService<Playlist> {

    PlaylistVO create(PlaylistDTO playlistDTO);

    PlaylistVO update(Long id, PlaylistDTO playlistDTO);

    void delete(Long id);

    List<PlaylistVO> listMine();

    /**
     * 歌单详情：创建者本人可查看任意歌单；其他人只能查看公开歌单（且只返回已上架歌曲）
     */
    PlaylistDetailVO detail(Long id);

    /** 公开歌单分页（is_public=1） */
    PageResult<PlaylistVO> pagePublic(long page, long size, String keyword);

    void addSong(Long playlistId, Long songId);

    void removeSong(Long playlistId, Long songId);
}
