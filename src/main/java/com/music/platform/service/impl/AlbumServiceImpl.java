package com.music.platform.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.music.platform.common.BusinessException;
import com.music.platform.common.PageResult;
import com.music.platform.common.ResultCode;
import com.music.platform.common.constant.BizConstants;
import com.music.platform.dto.AlbumDTO;
import com.music.platform.entity.Album;
import com.music.platform.entity.Artist;
import com.music.platform.entity.Song;
import com.music.platform.mapper.AlbumMapper;
import com.music.platform.mapper.ArtistMapper;
import com.music.platform.mapper.SongMapper;
import com.music.platform.service.AlbumService;
import com.music.platform.vo.AlbumVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AlbumServiceImpl extends ServiceImpl<AlbumMapper, Album> implements AlbumService {

    private final AlbumMapper albumMapper;
    private final ArtistMapper artistMapper;
    private final SongMapper songMapper;

    @Override
    public PageResult<AlbumVO> pageAlbums(long page, long size, String keyword, Long artistId) {
        Page<Album> pageParam = new Page<>(Math.max(page, 1), Math.min(Math.max(size, 1), 100));
        LambdaQueryWrapper<Album> wrapper = new LambdaQueryWrapper<Album>()
                .like(keyword != null && !keyword.isBlank(), Album::getTitle,
                        keyword == null ? "" : keyword.trim())
                .eq(artistId != null, Album::getArtistId, artistId)
                .orderByDesc(Album::getId);
        Page<Album> result = albumMapper.selectPage(pageParam, wrapper);
        return PageResult.of(result, toVOList(result.getRecords()));
    }

    @Override
    public List<AlbumVO> listByArtist(Long artistId) {
        List<Album> albums = albumMapper.selectList(new LambdaQueryWrapper<Album>()
                .eq(Album::getStatus, BizConstants.STATUS_ON)
                .eq(artistId != null, Album::getArtistId, artistId)
                .orderByDesc(Album::getId));
        return toVOList(albums);
    }

    @Override
    public AlbumVO getAlbum(Long id) {
        return toVOList(List.of(requireAlbum(id))).get(0);
    }

    @Override
    public AlbumVO create(AlbumDTO albumDTO) {
        validateArtist(albumDTO.getArtistId());
        Album album = new Album();
        apply(album, albumDTO);
        album.setArtistId(albumDTO.getArtistId());
        album.setStatus(BizConstants.STATUS_ON);
        albumMapper.insert(album);
        return getAlbum(album.getId());
    }

    @Override
    public AlbumVO update(Long id, AlbumDTO albumDTO) {
        Album album = requireAlbum(id);
        validateArtist(albumDTO.getArtistId());
        apply(album, albumDTO);
        album.setArtistId(albumDTO.getArtistId());
        albumMapper.updateById(album);
        return getAlbum(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        requireAlbum(id);
        Long songCount = songMapper.selectCount(new LambdaQueryWrapper<Song>()
                .eq(Song::getAlbumId, id));
        if (songCount != null && songCount > 0) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "该专辑下还有歌曲，无法删除");
        }
        albumMapper.deleteById(id);
    }

    // ==================== 音乐人端 ====================

    @Override
    public PageResult<AlbumVO> pageByArtist(Long artistId, long page, long size) {
        Page<Album> pageParam = new Page<>(Math.max(page, 1), Math.min(Math.max(size, 1), 100));
        Page<Album> result = albumMapper.selectPage(pageParam, new LambdaQueryWrapper<Album>()
                .eq(Album::getArtistId, artistId)
                .orderByDesc(Album::getId));
        return PageResult.of(result, toVOList(result.getRecords()));
    }

    @Override
    public AlbumVO createForArtist(Long artistId, AlbumDTO albumDTO) {
        Album album = new Album();
        apply(album, albumDTO);
        album.setArtistId(artistId);
        album.setStatus(BizConstants.STATUS_ON);
        albumMapper.insert(album);
        return getAlbum(album.getId());
    }

    @Override
    public AlbumVO updateForArtist(Long id, Long artistId, AlbumDTO albumDTO) {
        Album album = requireOwnAlbum(id, artistId);
        apply(album, albumDTO);
        albumMapper.updateById(album);
        return getAlbum(album.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteForArtist(Long id, Long artistId) {
        requireOwnAlbum(id, artistId);
        // 专辑内歌曲仅移出专辑
        songMapper.update(null, new LambdaUpdateWrapper<Song>()
                .eq(Song::getAlbumId, id)
                .set(Song::getAlbumId, null));
        albumMapper.deleteById(id);
    }

    private Album requireAlbum(Long id) {
        Album album = albumMapper.selectById(id);
        if (album == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "专辑不存在");
        }
        return album;
    }

    private Album requireOwnAlbum(Long id, Long artistId) {
        Album album = albumMapper.selectById(id);
        if (album == null || artistId == null || !Objects.equals(album.getArtistId(), artistId)) {
            throw new BusinessException(ResultCode.NOT_FOUND, "专辑不存在");
        }
        return album;
    }

    private void validateArtist(Long artistId) {
        if (artistId != null && artistMapper.selectById(artistId) == null) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "歌手不存在");
        }
    }

    private void apply(Album album, AlbumDTO albumDTO) {
        album.setTitle(albumDTO.getTitle().trim());
        album.setCoverUrl(albumDTO.getCoverUrl() == null ? "" : albumDTO.getCoverUrl().trim());
        album.setDescription(albumDTO.getDescription() == null ? "" : albumDTO.getDescription().trim());
        album.setReleaseDate(albumDTO.getReleaseDate());
        if (album.getStatus() == null) {
            album.setStatus(BizConstants.STATUS_ON);
        }
    }

    private List<AlbumVO> toVOList(List<Album> albums) {
        if (albums.isEmpty()) {
            return Collections.emptyList();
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
            return AlbumVO.builder()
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
        }).toList();
    }
}
