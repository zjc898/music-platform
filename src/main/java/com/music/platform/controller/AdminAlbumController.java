package com.music.platform.controller;

import com.music.platform.common.PageResult;
import com.music.platform.common.Result;
import com.music.platform.dto.AlbumDTO;
import com.music.platform.service.AlbumService;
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

@RestController
@RequestMapping("/api/admin/albums")
@RequiredArgsConstructor
public class AdminAlbumController {

    private final AlbumService albumService;

    @GetMapping
    public Result<PageResult<AlbumVO>> page(@RequestParam(defaultValue = "1") long page,
                                            @RequestParam(defaultValue = "10") long size,
                                            @RequestParam(required = false) String keyword,
                                            @RequestParam(required = false) Long artistId) {
        return Result.success(albumService.pageAlbums(page, size, keyword, artistId));
    }

    @GetMapping("/{id}")
    public Result<AlbumVO> detail(@PathVariable Long id) {
        return Result.success(albumService.getAlbum(id));
    }

    @PostMapping
    public Result<AlbumVO> create(@RequestBody @Valid AlbumDTO albumDTO) {
        return Result.success(albumService.create(albumDTO));
    }

    @PutMapping("/{id}")
    public Result<AlbumVO> update(@PathVariable Long id, @RequestBody @Valid AlbumDTO albumDTO) {
        return Result.success(albumService.update(id, albumDTO));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        albumService.delete(id);
        return Result.success();
    }
}
