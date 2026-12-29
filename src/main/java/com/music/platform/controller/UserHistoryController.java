package com.music.platform.controller;

import com.music.platform.common.PageResult;
import com.music.platform.common.Result;
import com.music.platform.service.PlayHistoryService;
import com.music.platform.vo.PlayHistoryVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/user/history")
@RequiredArgsConstructor
public class UserHistoryController {

    private final PlayHistoryService playHistoryService;

    @GetMapping
    public Result<PageResult<PlayHistoryVO>> page(@RequestParam(defaultValue = "1") long page,
                                                  @RequestParam(defaultValue = "10") long size) {
        return Result.success(playHistoryService.pageMine(page, size));
    }

    @DeleteMapping
    public Result<Void> clear() {
        playHistoryService.clearMine();
        return Result.success();
    }
}
