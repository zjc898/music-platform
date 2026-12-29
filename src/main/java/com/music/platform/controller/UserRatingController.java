package com.music.platform.controller;

import com.music.platform.common.Result;
import com.music.platform.dto.RatingDTO;
import com.music.platform.service.RatingService;
import com.music.platform.vo.RatingVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/user/songs/{songId}/rating")
@RequiredArgsConstructor
public class UserRatingController {

    private final RatingService ratingService;

    @PutMapping
    public Result<RatingVO> rate(@PathVariable Long songId,
                                 @RequestBody @Valid RatingDTO ratingDTO) {
        return Result.success(ratingService.rate(songId, ratingDTO));
    }

    @GetMapping
    public Result<RatingVO> getMine(@PathVariable Long songId) {
        return Result.success(ratingService.getMine(songId));
    }

    @DeleteMapping
    public Result<Void> remove(@PathVariable Long songId) {
        ratingService.remove(songId);
        return Result.success();
    }
}
