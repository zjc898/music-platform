package com.music.platform.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.music.platform.common.BusinessException;
import com.music.platform.common.PageResult;
import com.music.platform.common.ResultCode;
import com.music.platform.common.UserContext;
import com.music.platform.common.constant.BizConstants;
import com.music.platform.dto.PlaylistDTO;
import com.music.platform.entity.Playlist;
import com.music.platform.entity.PlaylistSong;
import com.music.platform.entity.Song;
import com.music.platform.entity.User;
import com.music.platform.mapper.PlaylistMapper;
import com.music.platform.mapper.PlaylistSongMapper;
import com.music.platform.mapper.SongMapper;
import com.music.platform.mapper.UserMapper;
import com.music.platform.service.PlaylistService;
import com.music.platform.service.SongService;
import com.music.platform.vo.PlaylistDetailVO;
import com.music.platform.vo.PlaylistVO;
import com.music.platform.vo.SongVO;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PlaylistServiceImpl extends ServiceImpl<PlaylistMapper, Playlist> implements PlaylistService {

    private final PlaylistMapper playlistMapper;
    private final PlaylistSongMapper playlistSongMapper;
    private final SongMapper songMapper;
    private final UserMapper userMapper;
    private final SongService songService;

    @Override
    public PlaylistVO create(PlaylistDTO playlistDTO) {
        Long userId = requireUserId();
        Playlist playlist = new Playlist();
        playlist.setUserId(userId);
        apply(playlist, playlistDTO, true);
        playlistMapper.insert(playlist);
        Playlist saved = playlistMapper.selectById(playlist.getId());
        return toVO(saved == null ? playlist : saved, 0L, userMapper.selectById(userId));
    }

    @Override
    public PlaylistVO update(Long id, PlaylistDTO playlistDTO) {
        Playlist playlist = getOwned(id);
        apply(playlist, playlistDTO, false);
        playlistMapper.updateById(playlist);
        Long songCount = playlistSongMapper.selectCount(new LambdaQueryWrapper<PlaylistSong>()
                .eq(PlaylistSong::getPlaylistId, id));
        Playlist saved = playlistMapper.selectById(id);
        return toVO(saved == null ? playlist : saved, songCount == null ? 0L : songCount,
                userMapper.selectById(playlist.getUserId()));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        getOwned(id);
        playlistSongMapper.delete(new LambdaQueryWrapper<PlaylistSong>()
                .eq(PlaylistSong::getPlaylistId, id));
        playlistMapper.deleteById(id);
    }

    @Override
    public List<PlaylistVO> listMine() {
        Long userId = requireUserId();
        List<Playlist> playlists = playlistMapper.selectList(new LambdaQueryWrapper<Playlist>()
                .eq(Playlist::getUserId, userId)
                .orderByDesc(Playlist::getId));
        if (playlists.isEmpty()) {
            return Collections.emptyList();
        }
        Map<Long, Long> countMap = countSongsByPlaylist(playlists.stream().map(Playlist::getId).toList());
        User owner = userMapper.selectById(userId);
        return playlists.stream()
                .map(playlist -> toVO(playlist, countMap.getOrDefault(playlist.getId(), 0L), owner))
                .toList();
    }

    @Override
    public PlaylistDetailVO detail(Long id) {
        Playlist playlist = playlistMapper.selectById(id);
        if (playlist == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "歌单不存在");
        }
        boolean owner = Objects.equals(playlist.getUserId(), UserContext.getUserId());
        boolean isPublic = Integer.valueOf(1).equals(playlist.getIsPublic());
        if (!owner && !isPublic) {
            throw new BusinessException(ResultCode.NOT_FOUND, "歌单不存在或未公开");
        }

        List<PlaylistSong> relations = playlistSongMapper.selectList(new LambdaQueryWrapper<PlaylistSong>()
                .eq(PlaylistSong::getPlaylistId, id)
                .orderByAsc(PlaylistSong::getSort)
                .orderByAsc(PlaylistSong::getId));
        List<Long> songIds = relations.stream()
                .map(PlaylistSong::getSongId)
                .toList();
        // 非创建者只能看到已上架歌曲
        List<SongVO> songs = songService.listSongsByIds(songIds, !owner);

        return PlaylistDetailVO.builder()
                .id(playlist.getId())
                .userId(playlist.getUserId())
                .ownerName(displayName(userMapper.selectById(playlist.getUserId())))
                .name(playlist.getName())
                .description(playlist.getDescription())
                .coverUrl(playlist.getCoverUrl())
                .isPublic(playlist.getIsPublic())
                .songCount((long) songs.size())
                .createdAt(playlist.getCreatedAt())
                .updatedAt(playlist.getUpdatedAt())
                .songs(songs)
                .build();
    }

    @Override
    public PageResult<PlaylistVO> pagePublic(long page, long size, String keyword) {
        Page<Playlist> pageParam = new Page<>(Math.max(page, 1), Math.min(Math.max(size, 1), 100));
        LambdaQueryWrapper<Playlist> wrapper = new LambdaQueryWrapper<Playlist>()
                .eq(Playlist::getIsPublic, 1)
                .like(keyword != null && !keyword.isBlank(), Playlist::getName,
                        keyword == null ? "" : keyword.trim())
                .orderByDesc(Playlist::getId);
        Page<Playlist> result = playlistMapper.selectPage(pageParam, wrapper);
        if (result.getRecords().isEmpty()) {
            return PageResult.of(result, Collections.emptyList());
        }

        List<Long> playlistIds = result.getRecords().stream().map(Playlist::getId).toList();
        Map<Long, Long> countMap = countSongsByPlaylist(playlistIds);
        Set<Long> userIds = result.getRecords().stream().map(Playlist::getUserId).collect(Collectors.toSet());
        Map<Long, User> userMap = userMapper.selectBatchIds(userIds).stream()
                .collect(Collectors.toMap(User::getId, user -> user));
        List<PlaylistVO> records = result.getRecords().stream()
                .map(playlist -> toVO(playlist, countMap.getOrDefault(playlist.getId(), 0L),
                        userMap.get(playlist.getUserId())))
                .toList();
        return PageResult.of(result, records);
    }

    @Override
    public void addSong(Long playlistId, Long songId) {
        getOwned(playlistId);
        Song song = songMapper.selectById(songId);
        if (song == null || !BizConstants.STATUS_ON.equals(song.getStatus())) {
            throw new BusinessException(ResultCode.NOT_FOUND, "歌曲不存在或已下架");
        }

        Long count = playlistSongMapper.selectCount(new LambdaQueryWrapper<PlaylistSong>()
                .eq(PlaylistSong::getPlaylistId, playlistId)
                .eq(PlaylistSong::getSongId, songId));
        if (count != null && count > 0) {
            return;
        }

        PlaylistSong last = playlistSongMapper.selectOne(new LambdaQueryWrapper<PlaylistSong>()
                .eq(PlaylistSong::getPlaylistId, playlistId)
                .orderByDesc(PlaylistSong::getSort)
                .orderByDesc(PlaylistSong::getId)
                .last("LIMIT 1"));
        int nextSort = last == null || last.getSort() == null ? 1 : last.getSort() + 1;

        PlaylistSong relation = new PlaylistSong();
        relation.setPlaylistId(playlistId);
        relation.setSongId(songId);
        relation.setSort(nextSort);
        try {
            playlistSongMapper.insert(relation);
        } catch (DuplicateKeyException ignored) {
            // 并发重复添加，按已添加处理
        }
    }

    @Override
    public void removeSong(Long playlistId, Long songId) {
        getOwned(playlistId);
        playlistSongMapper.delete(new LambdaQueryWrapper<PlaylistSong>()
                .eq(PlaylistSong::getPlaylistId, playlistId)
                .eq(PlaylistSong::getSongId, songId));
    }

    private Map<Long, Long> countSongsByPlaylist(List<Long> playlistIds) {
        if (playlistIds == null || playlistIds.isEmpty()) {
            return Collections.emptyMap();
        }
        List<PlaylistSong> relations = playlistSongMapper.selectList(new LambdaQueryWrapper<PlaylistSong>()
                .in(PlaylistSong::getPlaylistId, playlistIds));
        return relations.stream()
                .collect(Collectors.groupingBy(PlaylistSong::getPlaylistId, Collectors.counting()));
    }

    private Playlist getOwned(Long id) {
        Long userId = requireUserId();
        Playlist playlist = playlistMapper.selectOne(new LambdaQueryWrapper<Playlist>()
                .eq(Playlist::getId, id)
                .eq(Playlist::getUserId, userId));
        if (playlist == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "歌单不存在");
        }
        return playlist;
    }

    private Long requireUserId() {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }
        return userId;
    }

    private void apply(Playlist playlist, PlaylistDTO playlistDTO, boolean creating) {
        playlist.setName(playlistDTO.getName().trim());
        playlist.setDescription(playlistDTO.getDescription() == null ? "" : playlistDTO.getDescription().trim());
        playlist.setCoverUrl(playlistDTO.getCoverUrl() == null ? "" : playlistDTO.getCoverUrl().trim());
        if (playlistDTO.getIsPublic() != null) {
            playlist.setIsPublic(playlistDTO.getIsPublic() == 0 ? 0 : 1);
        } else if (creating) {
            playlist.setIsPublic(1);
        }
    }

    private String displayName(User user) {
        if (user == null) {
            return null;
        }
        return user.getNickname() == null || user.getNickname().isBlank()
                ? user.getUsername() : user.getNickname();
    }

    private PlaylistVO toVO(Playlist playlist, Long songCount, User owner) {
        return PlaylistVO.builder()
                .id(playlist.getId())
                .userId(playlist.getUserId())
                .ownerName(displayName(owner))
                .name(playlist.getName())
                .description(playlist.getDescription())
                .coverUrl(playlist.getCoverUrl())
                .isPublic(playlist.getIsPublic())
                .songCount(songCount)
                .createdAt(playlist.getCreatedAt())
                .updatedAt(playlist.getUpdatedAt())
                .build();
    }
}
