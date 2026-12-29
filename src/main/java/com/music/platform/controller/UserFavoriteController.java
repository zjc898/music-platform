package com.music.platform.controller;

import com.music.platform.common.PageResult;
import com.music.platform.common.Result;
import com.music.platform.service.FavoriteService;
import com.music.platform.vo.FavoriteIdsVO;
import com.music.platform.vo.FavoriteVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/user/favorites")
@RequiredArgsConstructor
public class UserFavoriteController {

    private final FavoriteService favoriteService;

    @GetMapping
    public Result<PageResult<FavoriteVO>> page(@RequestParam(defaultValue = "1") long page,
                                               @RequestParam(defaultValue = "10") long size,
                                               @RequestParam(required = false) String type) {
        return Result.success(favoriteService.pageMine(page, size, type));
    }

    @GetMapping("/ids")
    public Result<FavoriteIdsVO> ids() {
        return Result.success(favoriteService.listMyIds());
    }

    @PostMapping("/{type}/{targetId}")
    public Result<Void> add(@PathVariable String type, @PathVariable Long targetId) {
        favoriteService.add(type, targetId);
        return Result.success();
    }

    @DeleteMapping("/{type}/{targetId}")
    public Result<Void> remove(@PathVariable String type, @PathVariable Long targetId) {
        favoriteService.remove(type, targetId);
        return Result.success();
    }

    @GetMapping("/{type}/{targetId}/check")
    public Result<Boolean> check(@PathVariable String type, @PathVariable Long targetId) {
        return Result.success(favoriteService.check(type, targetId));
    }
}
