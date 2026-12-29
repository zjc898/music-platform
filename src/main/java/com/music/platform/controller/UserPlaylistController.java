package com.music.platform.controller;

import com.music.platform.common.Result;
import com.music.platform.dto.PlaylistDTO;
import com.music.platform.service.PlaylistService;
import com.music.platform.vo.PlaylistDetailVO;
import com.music.platform.vo.PlaylistVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/user/playlists")
@RequiredArgsConstructor
public class UserPlaylistController {

    private final PlaylistService playlistService;

    @GetMapping
    public Result<List<PlaylistVO>> listMine() {
        return Result.success(playlistService.listMine());
    }

    @PostMapping
    public Result<PlaylistVO> create(@RequestBody @Valid PlaylistDTO playlistDTO) {
        return Result.success(playlistService.create(playlistDTO));
    }

    @GetMapping("/{id}")
    public Result<PlaylistDetailVO> detail(@PathVariable Long id) {
        return Result.success(playlistService.detail(id));
    }

    @PutMapping("/{id}")
    public Result<PlaylistVO> update(@PathVariable Long id, @RequestBody @Valid PlaylistDTO playlistDTO) {
        return Result.success(playlistService.update(id, playlistDTO));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        playlistService.delete(id);
        return Result.success();
    }

    @PostMapping("/{id}/songs/{songId}")
    public Result<Void> addSong(@PathVariable Long id, @PathVariable Long songId) {
        playlistService.addSong(id, songId);
        return Result.success();
    }

    @DeleteMapping("/{id}/songs/{songId}")
    public Result<Void> removeSong(@PathVariable Long id, @PathVariable Long songId) {
        playlistService.removeSong(id, songId);
        return Result.success();
    }
}
