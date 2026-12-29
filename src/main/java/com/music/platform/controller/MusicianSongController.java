package com.music.platform.controller;

import com.music.platform.common.PageResult;
import com.music.platform.common.Result;
import com.music.platform.dto.SongDTO;
import com.music.platform.service.SongService;
import com.music.platform.vo.SongVO;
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
 * 音乐人作品管理（需 MUSICIAN 角色，AuthInterceptor 已校验）
 * 上传流程：先 POST /api/user/files/upload?type=audio 拿到 fileUrl，再调用本控制器创建/修改作品
 */
@RestController
@RequestMapping("/api/musician/songs")
@RequiredArgsConstructor
public class MusicianSongController {

    private final SongService songService;

    @GetMapping
    public Result<PageResult<SongVO>> page(@RequestParam(defaultValue = "1") long page,
                                           @RequestParam(defaultValue = "10") long size,
                                           @RequestParam(required = false) String status) {
        return Result.success(songService.pageByUploader(page, size, status));
    }

    @GetMapping("/{id}")
    public Result<SongVO> detail(@PathVariable Long id) {
        return Result.success(songService.getForMusician(id));
    }

    @PostMapping
    public Result<SongVO> create(@RequestBody @Valid SongDTO songDTO) {
        return Result.success(songService.createByMusician(songDTO));
    }

    @PutMapping("/{id}")
    public Result<SongVO> update(@PathVariable Long id, @RequestBody @Valid SongDTO songDTO) {
        return Result.success(songService.updateByMusician(id, songDTO));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        songService.deleteByMusician(id);
        return Result.success();
    }
}
