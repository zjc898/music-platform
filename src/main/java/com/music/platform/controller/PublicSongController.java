package com.music.platform.controller;

import com.music.platform.common.PageResult;
import com.music.platform.common.Result;
import com.music.platform.dto.PlayDTO;
import com.music.platform.service.PlayHistoryService;
import com.music.platform.service.SongService;
import com.music.platform.vo.SongVO;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/public/songs")
@RequiredArgsConstructor
public class PublicSongController {

    private final SongService songService;
    private final PlayHistoryService playHistoryService;

    @GetMapping
    public Result<PageResult<SongVO>> page(@RequestParam(defaultValue = "1") long page,
                                           @RequestParam(defaultValue = "10") long size,
                                           @RequestParam(required = false) String keyword,
                                           @RequestParam(required = false) String genre,
                                           @RequestParam(required = false) Long artistId,
                                           @RequestParam(required = false) Long albumId,
                                           @RequestParam(required = false) Long categoryId) {
        return Result.success(songService.pageForPublic(page, size, keyword, genre, artistId, albumId, categoryId));
    }

    @GetMapping("/{id}")
    public Result<SongVO> detail(@PathVariable Long id) {
        return Result.success(songService.getForPublic(id));
    }

    /**
     * 播放上报：请求体可传 playDuration（本次播放秒数），达到 30 秒才计入播放量；
     * 登录用户的播放记录会关联账号，游客也可上报（user_id 为空）
     */
    @PostMapping("/{id}/play")
    public Result<Long> play(@PathVariable Long id,
                             @RequestBody(required = false) @Valid PlayDTO playDTO,
                             HttpServletRequest request) {
        Integer duration = playDTO == null ? null : playDTO.getPlayDuration();
        long playCount = playHistoryService.recordPlay(id, duration, resolveClientIp(request));
        return Result.success(playCount);
    }

    private String resolveClientIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        String ip;
        if (forwarded != null && !forwarded.isBlank()) {
            ip = forwarded.split(",")[0].trim();
        } else {
            String realIp = request.getHeader("X-Real-IP");
            ip = (realIp != null && !realIp.isBlank()) ? realIp.trim() : request.getRemoteAddr();
        }
        if (ip == null || ip.isBlank()) {
            return "";
        }
        return ip.length() > 50 ? ip.substring(0, 50) : ip;
    }
}
