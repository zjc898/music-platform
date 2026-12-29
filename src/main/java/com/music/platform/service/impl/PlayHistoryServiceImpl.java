package com.music.platform.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.music.platform.common.BusinessException;
import com.music.platform.common.PageResult;
import com.music.platform.common.ResultCode;
import com.music.platform.common.UserContext;
import com.music.platform.common.constant.BizConstants;
import com.music.platform.entity.PlayRecord;
import com.music.platform.entity.Song;
import com.music.platform.mapper.PlayRecordMapper;
import com.music.platform.mapper.SongMapper;
import com.music.platform.service.PlayHistoryService;
import com.music.platform.service.SongService;
import com.music.platform.vo.PlayHistoryVO;
import com.music.platform.vo.SongVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PlayHistoryServiceImpl extends ServiceImpl<PlayRecordMapper, PlayRecord> implements PlayHistoryService {

    private final PlayRecordMapper playRecordMapper;
    private final SongMapper songMapper;
    private final SongService songService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public long recordPlay(Long songId, Integer playDuration, String ip) {
        Song song = songMapper.selectById(songId);
        if (song == null || !BizConstants.STATUS_ON.equals(song.getStatus())) {
            throw new BusinessException(ResultCode.NOT_FOUND, "歌曲不存在或已下架");
        }

        int duration = playDuration == null ? 0 : Math.max(playDuration, 0);
        boolean counted = duration >= BizConstants.PLAY_COUNT_THRESHOLD_SECONDS;

        PlayRecord record = new PlayRecord();
        // 未登录访客与游客登录模式的 user_id 均为 null：游客只计播放量，不写入共享账号的播放历史
        Long userId = UserContext.getUserId();
        if (userId != null && BizConstants.ROLE_GUEST.equals(UserContext.getRole())) {
            userId = null;
        }
        record.setUserId(userId);
        record.setSongId(songId);
        record.setPlayDuration(duration);
        record.setCounted(counted ? 1 : 0);
        record.setIp(ip == null ? "" : ip);
        playRecordMapper.insert(record);

        if (counted) {
            songMapper.update(null, new LambdaUpdateWrapper<Song>()
                    .eq(Song::getId, songId)
                    .setSql("play_count = play_count + 1"));
        }

        Song latest = songMapper.selectById(songId);
        return latest == null || latest.getPlayCount() == null ? 0L : latest.getPlayCount();
    }

    @Override
    public PageResult<PlayHistoryVO> pageMine(long page, long size) {
        Long userId = requireUserId();
        long pageNo = Math.max(page, 1);
        long pageSize = Math.min(Math.max(size, 1), 100);
        long total = playRecordMapper.countPlaySongs(userId);

        List<Map<String, Object>> rows = playRecordMapper.selectPlayHistory(
                userId, (pageNo - 1) * pageSize, pageSize);
        if (rows.isEmpty()) {
            return new PageResult<>(Collections.emptyList(), total, pageNo, pageSize, 0);
        }

        List<Long> songIds = rows.stream()
                .map(row -> ((Number) row.get("songId")).longValue())
                .toList();
        Map<Long, SongVO> songMap = songService.listSongsByIds(songIds, false).stream()
                .collect(Collectors.toMap(SongVO::getId, Function.identity()));

        List<PlayHistoryVO> records = rows.stream()
                .map(row -> {
                    Long songId = ((Number) row.get("songId")).longValue();
                    SongVO song = songMap.get(songId);
                    if (song == null) {
                        return null;
                    }
                    Object lastPlayed = row.get("lastPlayedAt");
                    LocalDateTime lastPlayedAt = lastPlayed instanceof Timestamp timestamp
                            ? timestamp.toLocalDateTime()
                            : (LocalDateTime) lastPlayed;
                    return PlayHistoryVO.builder()
                            .song(song)
                            .lastPlayedAt(lastPlayedAt)
                            .playTimes(((Number) row.get("playTimes")).longValue())
                            .build();
                })
                .filter(vo -> vo != null)
                .toList();

        long pages = (total + pageSize - 1) / pageSize;
        return new PageResult<>(records, total, pageNo, pageSize, pages);
    }

    @Override
    public void clearMine() {
        Long userId = requireUserId();
        playRecordMapper.delete(new LambdaQueryWrapper<PlayRecord>()
                .eq(PlayRecord::getUserId, userId));
    }

    private Long requireUserId() {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }
        return userId;
    }
}
