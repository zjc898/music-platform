package com.music.platform.controller;

import com.music.platform.common.PageResult;
import com.music.platform.common.Result;
import com.music.platform.dto.AuditDTO;
import com.music.platform.dto.SongDTO;
import com.music.platform.service.SongService;
import com.music.platform.vo.SongVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/songs")
@RequiredArgsConstructor
public class AdminSongController {

    private final SongService songService;

    @GetMapping
    public Result<PageResult<SongVO>> page(@RequestParam(defaultValue = "1") long page,
                                           @RequestParam(defaultValue = "10") long size,
                                           @RequestParam(required = false) String keyword,
                                           @RequestParam(required = false) String genre,
                                           @RequestParam(required = false) Long artistId,
                                           @RequestParam(required = false) Long albumId,
                                           @RequestParam(required = false) Long categoryId,
                                           @RequestParam(required = false) String status) {
        return Result.success(songService.pageForAdmin(page, size, keyword, genre, artistId, albumId, categoryId, status));
    }

    @GetMapping("/{id}")
    public Result<SongVO> detail(@PathVariable Long id) {
        return Result.success(songService.getForAdmin(id));
    }

    @PostMapping
    public Result<SongVO> create(@RequestBody @Valid SongDTO songDTO) {
        return Result.success(songService.create(songDTO));
    }

    @PutMapping("/{id}")
    public Result<SongVO> update(@PathVariable Long id, @RequestBody @Valid SongDTO songDTO) {
        return Result.success(songService.update(id, songDTO));
    }

    /** 上下架：仅允许 ON / OFF */
    @PatchMapping("/{id}/status")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestParam String status) {
        songService.updateStatus(id, status);
        return Result.success();
    }

    /** 审核音乐人上传的作品：pass=true 通过并上架；pass=false 驳回（需填写 reason） */
    @PatchMapping("/{id}/audit")
    public Result<Void> audit(@PathVariable Long id, @RequestBody @Valid AuditDTO auditDTO) {
        songService.audit(id, auditDTO);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        songService.delete(id);
        return Result.success();
    }
}
