package com.music.platform.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.music.platform.common.BusinessException;
import com.music.platform.common.PageResult;
import com.music.platform.common.ResultCode;
import com.music.platform.common.UserContext;
import com.music.platform.common.constant.BizConstants;
import com.music.platform.entity.Album;
import com.music.platform.entity.Artist;
import com.music.platform.entity.Favorite;
import com.music.platform.entity.Song;
import com.music.platform.mapper.AlbumMapper;
import com.music.platform.mapper.ArtistMapper;
import com.music.platform.mapper.FavoriteMapper;
import com.music.platform.mapper.SongMapper;
import com.music.platform.service.FavoriteService;
import com.music.platform.service.SongService;
import com.music.platform.vo.AlbumVO;
import com.music.platform.vo.ArtistVO;
import com.music.platform.vo.FavoriteIdsVO;
import com.music.platform.vo.FavoriteVO;
import com.music.platform.vo.SongVO;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class FavoriteServiceImpl extends ServiceImpl<FavoriteMapper, Favorite> implements FavoriteService {

    private final FavoriteMapper favoriteMapper;
    private final SongMapper songMapper;
    private final ArtistMapper artistMapper;
    private final AlbumMapper albumMapper;
    private final SongService songService;

    @Override
    public void add(String targetType, Long targetId) {
        String type = normalizeType(targetType);
        Long userId = requireUserId();
        validateTargetExists(type, targetId);

        Long count = favoriteMapper.selectCount(new LambdaQueryWrapper<Favorite>()
                .eq(Favorite::getUserId, userId)
                .eq(Favorite::getTargetType, type)
                .eq(Favorite::getTargetId, targetId));
        if (count != null && count > 0) {
            return;
        }

        Favorite favorite = new Favorite();
        favorite.setUserId(userId);
        favorite.setTargetType(type);
        favorite.setTargetId(targetId);
        try {
            favoriteMapper.insert(favorite);
        } catch (DuplicateKeyException ignored) {
            // 并发重复收藏，按已收藏处理
        }
    }

    @Override
    public void remove(String targetType, Long targetId) {
        String type = normalizeType(targetType);
        Long userId = requireUserId();
        favoriteMapper.delete(new LambdaQueryWrapper<Favorite>()
                .eq(Favorite::getUserId, userId)
                .eq(Favorite::getTargetType, type)
                .eq(Favorite::getTargetId, targetId));
    }

    @Override
    public boolean check(String targetType, Long targetId) {
        String type = normalizeType(targetType);
        Long userId = requireUserId();
        Long count = favoriteMapper.selectCount(new LambdaQueryWrapper<Favorite>()
                .eq(Favorite::getUserId, userId)
                .eq(Favorite::getTargetType, type)
                .eq(Favorite::getTargetId, targetId));
        return count != null && count > 0;
    }

    @Override
    public FavoriteIdsVO listMyIds() {
        Long userId = requireUserId();
        List<Favorite> all = favoriteMapper.selectList(new LambdaQueryWrapper<Favorite>()
                .eq(Favorite::getUserId, userId));

        List<Long> songIds = filterIds(all, BizConstants.FAVORITE_TYPE_SONG);
        List<Long> artistIds = filterIds(all, BizConstants.FAVORITE_TYPE_ARTIST);
        List<Long> albumIds = filterIds(all, BizConstants.FAVORITE_TYPE_ALBUM);
        return FavoriteIdsVO.builder()
                .songIds(songIds)
                .artistIds(artistIds)
                .albumIds(albumIds)
                .build();
    }

    @Override
    public PageResult<FavoriteVO> pageMine(long page, long size, String targetType) {
        Long userId = requireUserId();
        String type = targetType == null || targetType.isBlank() ? null : normalizeType(targetType);

        Page<Favorite> pageParam = new Page<>(Math.max(page, 1), Math.min(Math.max(size, 1), 100));
        Page<Favorite> result = favoriteMapper.selectPage(pageParam,
                new LambdaQueryWrapper<Favorite>()
                        .eq(Favorite::getUserId, userId)
                        .eq(type != null, Favorite::getTargetType, type)
                        .orderByDesc(Favorite::getCreatedAt)
                        .orderByDesc(Favorite::getId));

        List<FavoriteVO> records = toVOList(result.getRecords());
        return PageResult.of(result, records);
    }

    // ==================== 内部方法 ====================

    private List<Long> filterIds(List<Favorite> all, String type) {
        return all.stream()
                .filter(f -> type.equals(f.getTargetType()))
                .map(Favorite::getTargetId)
                .toList();
    }

    private List<FavoriteVO> toVOList(List<Favorite> favorites) {
        if (favorites.isEmpty()) {
            return Collections.emptyList();
        }

        List<Long> songIds = filterIds(favorites, BizConstants.FAVORITE_TYPE_SONG);
        List<Long> artistIds = filterIds(favorites, BizConstants.FAVORITE_TYPE_ARTIST);
        List<Long> albumIds = filterIds(favorites, BizConstants.FAVORITE_TYPE_ALBUM);

        Map<Long, SongVO> songMap = songIds.isEmpty()
                ? Collections.emptyMap()
                : songService.listSongsByIds(songIds, true).stream()
                        .collect(Collectors.toMap(SongVO::getId, Function.identity()));

        Map<Long, Artist> artistEntityMap = artistIds.isEmpty()
                ? Collections.emptyMap()
                : artistMapper.selectBatchIds(artistIds).stream()
                        .collect(Collectors.toMap(Artist::getId, Function.identity()));

        Map<Long, AlbumVO> albumMap = albumIds.isEmpty()
                ? Collections.emptyMap()
                : buildAlbumMap(albumMapper.selectBatchIds(albumIds));

        return favorites.stream().map(favorite -> {
            FavoriteVO.FavoriteVOBuilder builder = FavoriteVO.builder()
                    .id(favorite.getId())
                    .targetType(favorite.getTargetType())
                    .targetId(favorite.getTargetId())
                    .createdAt(favorite.getCreatedAt());
            switch (favorite.getTargetType()) {
                case BizConstants.FAVORITE_TYPE_SONG -> builder.song(songMap.get(favorite.getTargetId()));
                case BizConstants.FAVORITE_TYPE_ARTIST -> builder.artist(toArtistVO(artistEntityMap.get(favorite.getTargetId())));
                case BizConstants.FAVORITE_TYPE_ALBUM -> builder.album(albumMap.get(favorite.getTargetId()));
                default -> {
                }
            }
            return builder.build();
        }).toList();
    }

    private Map<Long, AlbumVO> buildAlbumMap(List<Album> albums) {
        if (albums.isEmpty()) {
            return Collections.emptyMap();
        }
        Set<Long> artistIds = albums.stream()
                .map(Album::getArtistId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        Map<Long, Artist> artistMap = artistIds.isEmpty()
                ? Collections.emptyMap()
                : artistMapper.selectBatchIds(artistIds).stream()
                        .collect(Collectors.toMap(Artist::getId, Function.identity()));

        return albums.stream().map(album -> {
            Artist artist = album.getArtistId() == null ? null : artistMap.get(album.getArtistId());
            AlbumVO vo = AlbumVO.builder()
                    .id(album.getId())
                    .title(album.getTitle())
                    .artistId(album.getArtistId())
                    .artistName(artist == null ? null : artist.getName())
                    .coverUrl(album.getCoverUrl())
                    .description(album.getDescription())
                    .releaseDate(album.getReleaseDate())
                    .status(album.getStatus())
                    .createdAt(album.getCreatedAt())
                    .updatedAt(album.getUpdatedAt())
                    .build();
            return Map.entry(vo.getId(), vo);
        }).collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
    }

    private ArtistVO toArtistVO(Artist artist) {
        if (artist == null) {
            return null;
        }
        return ArtistVO.builder()
                .id(artist.getId())
                .name(artist.getName())
                .avatar(artist.getAvatar())
                .intro(artist.getIntro())
                .status(artist.getStatus())
                .createdAt(artist.getCreatedAt())
                .build();
    }

    private void validateTargetExists(String type, Long targetId) {
        if (targetId == null) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "收藏目标不能为空");
        }
        switch (type) {
            case BizConstants.FAVORITE_TYPE_SONG -> {
                Song song = songMapper.selectById(targetId);
                if (song == null || !BizConstants.STATUS_ON.equals(song.getStatus())) {
                    throw new BusinessException(ResultCode.NOT_FOUND, "歌曲不存在或已下架");
                }
            }
            case BizConstants.FAVORITE_TYPE_ARTIST -> {
                Artist artist = artistMapper.selectById(targetId);
                if (artist == null || !BizConstants.STATUS_ACTIVE.equals(artist.getStatus())) {
                    throw new BusinessException(ResultCode.NOT_FOUND, "歌手不存在或已停用");
                }
            }
            case BizConstants.FAVORITE_TYPE_ALBUM -> {
                Album album = albumMapper.selectById(targetId);
                if (album == null || !BizConstants.STATUS_ON.equals(album.getStatus())) {
                    throw new BusinessException(ResultCode.NOT_FOUND, "专辑不存在或已下架");
                }
            }
            default -> throw new BusinessException(ResultCode.BAD_REQUEST, "未知的收藏类型");
        }
    }

    private String normalizeType(String targetType) {
        if (targetType == null || targetType.isBlank()) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "收藏类型不能为空");
        }
        String type = targetType.trim().toUpperCase();
        if (!BizConstants.FAVORITE_TYPE_SONG.equals(type)
                && !BizConstants.FAVORITE_TYPE_ARTIST.equals(type)
                && !BizConstants.FAVORITE_TYPE_ALBUM.equals(type)) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "收藏类型只能是 SONG / ARTIST / ALBUM");
        }
        return type;
    }

    private Long requireUserId() {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }
        return userId;
    }
}
