package com.music.platform.controller;

import com.music.platform.common.BusinessException;
import com.music.platform.common.PageResult;
import com.music.platform.common.Result;
import com.music.platform.common.ResultCode;
import com.music.platform.dto.ArtistDTO;
import com.music.platform.entity.Artist;
import com.music.platform.service.ArtistService;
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

@RestController
@RequestMapping("/api/admin/artists")
@RequiredArgsConstructor
public class AdminArtistController {

    private final ArtistService artistService;

    @GetMapping
    public Result<PageResult<Artist>> page(@RequestParam(defaultValue = "1") long page,
                                           @RequestParam(defaultValue = "10") long size,
                                           @RequestParam(required = false) String keyword) {
        return Result.success(artistService.pageArtists(page, size, keyword));
    }

    @GetMapping("/{id}")
    public Result<Artist> detail(@PathVariable Long id) {
        Artist artist = artistService.getById(id);
        if (artist == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "歌手不存在");
        }
        return Result.success(artist);
    }

    @PostMapping
    public Result<Artist> create(@RequestBody @Valid ArtistDTO artistDTO) {
        return Result.success(artistService.create(artistDTO));
    }

    @PutMapping("/{id}")
    public Result<Artist> update(@PathVariable Long id, @RequestBody @Valid ArtistDTO artistDTO) {
        return Result.success(artistService.update(id, artistDTO));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        artistService.delete(id);
        return Result.success();
    }
}
