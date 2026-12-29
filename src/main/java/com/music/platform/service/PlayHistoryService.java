package com.music.platform.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.music.platform.common.PageResult;
import com.music.platform.entity.PlayRecord;
import com.music.platform.vo.PlayHistoryVO;

public interface PlayHistoryService extends IService<PlayRecord> {

    /**
     * 记录一次播放：播放时长达到 30 秒才计入播放量，返回歌曲最新播放量
     *
     * @param songId       歌曲ID
     * @param playDuration 本次播放时长（秒），可为空（按 0 处理）
     * @param ip           客户端IP
     * @return 歌曲最新播放量
     */
    long recordPlay(Long songId, Integer playDuration, String ip);

    PageResult<PlayHistoryVO> pageMine(long page, long size);

    void clearMine();
}
