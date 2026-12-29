package com.music.platform.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.music.platform.common.BusinessException;
import com.music.platform.common.PageResult;
import com.music.platform.common.ResultCode;
import com.music.platform.common.constant.BizConstants;
import com.music.platform.dto.ArtistDTO;
import com.music.platform.entity.Album;
import com.music.platform.entity.Artist;
import com.music.platform.entity.Song;
import com.music.platform.mapper.AlbumMapper;
import com.music.platform.mapper.ArtistMapper;
import com.music.platform.mapper.SongMapper;
import com.music.platform.service.ArtistService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ArtistServiceImpl extends ServiceImpl<ArtistMapper, Artist> implements ArtistService {

    private final ArtistMapper artistMapper;
    private final AlbumMapper albumMapper;
    private final SongMapper songMapper;

    @Override
    public PageResult<Artist> pageArtists(long page, long size, String keyword) {
        Page<Artist> pageParam = new Page<>(Math.max(page, 1), Math.min(Math.max(size, 1), 100));
        LambdaQueryWrapper<Artist> wrapper = new LambdaQueryWrapper<Artist>()
                .like(keyword != null && !keyword.isBlank(), Artist::getName,
                        keyword == null ? "" : keyword.trim())
                .orderByDesc(Artist::getId);
        return PageResult.of(artistMapper.selectPage(pageParam, wrapper));
    }

    @Override
    public List<Artist> listAll() {
        return artistMapper.selectList(new LambdaQueryWrapper<Artist>()
                .eq(Artist::getStatus, BizConstants.STATUS_ACTIVE)
                .orderByAsc(Artist::getName));
    }

    @Override
    public Artist create(ArtistDTO artistDTO) {
        Artist artist = new Artist();
        apply(artist, artistDTO);
        artist.setStatus(BizConstants.STATUS_ACTIVE);
        artistMapper.insert(artist);
        Artist saved = artistMapper.selectById(artist.getId());
        return saved == null ? artist : saved;
    }

    @Override
    public Artist update(Long id, ArtistDTO artistDTO) {
        Artist artist = artistMapper.selectById(id);
        if (artist == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "歌手不存在");
        }
        apply(artist, artistDTO);
        artistMapper.updateById(artist);
        Artist saved = artistMapper.selectById(id);
        return saved == null ? artist : saved;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        Artist artist = artistMapper.selectById(id);
        if (artist == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "歌手不存在");
        }
        Long songCount = songMapper.selectCount(new LambdaQueryWrapper<Song>()
                .eq(Song::getArtistId, id));
        if (songCount != null && songCount > 0) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "该歌手名下还有歌曲，无法删除");
        }
        Long albumCount = albumMapper.selectCount(new LambdaQueryWrapper<Album>()
                .eq(Album::getArtistId, id));
        if (albumCount != null && albumCount > 0) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "该歌手名下还有专辑，无法删除");
        }
        artistMapper.deleteById(id);
    }

    @Override
    public Artist getByUserId(Long userId) {
        if (userId == null) {
            return null;
        }
        return artistMapper.selectOne(new LambdaQueryWrapper<Artist>()
                .eq(Artist::getUserId, userId));
    }

    private void apply(Artist artist, ArtistDTO artistDTO) {
        artist.setName(artistDTO.getName().trim());
        artist.setAvatar(artistDTO.getAvatar() == null ? "" : artistDTO.getAvatar().trim());
        artist.setIntro(artistDTO.getIntro() == null ? "" : artistDTO.getIntro().trim());
    }
}
