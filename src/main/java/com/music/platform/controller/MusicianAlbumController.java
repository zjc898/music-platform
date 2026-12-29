package com.music.platform.controller;

import com.music.platform.common.BusinessException;
import com.music.platform.common.PageResult;
import com.music.platform.common.Result;
import com.music.platform.common.ResultCode;
import com.music.platform.common.UserContext;
import com.music.platform.dto.AlbumDTO;
import com.music.platform.entity.Artist;
import com.music.platform.service.AlbumService;
import com.music.platform.service.ArtistService;
import com.music.platform.vo.AlbumVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 音乐人专辑管理（需 MUSICIAN 角色）
 */
@RestController
@RequestMapping("/api/musician/albums")
@RequiredArgsConstructor
public class MusicianAlbumController {

    private final AlbumService albumService;
    private final ArtistService artistService;

    @GetMapping
    public Result<PageResult<AlbumVO>> page(@RequestParam(defaultValue = "1") long page,
                                            @RequestParam(defaultValue = "10") long size) {
        return Result.success(albumService.pageByArtist(requireArtist().getId(), page, size));
    }

    @PostMapping
    public Result<AlbumVO> create(@RequestBody @Valid AlbumDTO albumDTO) {
        return Result.success(albumService.createForArtist(requireArtist().getId(), albumDTO));
    }

    @PutMapping("/{id}")
    public Result<AlbumVO> update(@PathVariable Long id, @RequestBody @Valid AlbumDTO albumDTO) {
        return Result.success(albumService.updateForArtist(id, requireArtist().getId(), albumDTO));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        albumService.deleteForArtist(id, requireArtist().getId());
        return Result.success();
    }

    private Artist requireArtist() {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }
        Artist artist = artistService.getByUserId(userId);
        if (artist == null) {
            throw new BusinessException(ResultCode.FORBIDDEN, "请先完成音乐人认证");
        }
        return artist;
    }
}
