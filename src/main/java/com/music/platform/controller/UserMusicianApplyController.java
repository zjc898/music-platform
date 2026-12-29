package com.music.platform.controller;

import com.music.platform.common.Result;
import com.music.platform.dto.MusicianApplyDTO;
import com.music.platform.service.MusicianApplyService;
import com.music.platform.vo.MusicianApplyVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/user/musician-apply")
@RequiredArgsConstructor
public class UserMusicianApplyController {

    private final MusicianApplyService musicianApplyService;

    @GetMapping
    public Result<List<MusicianApplyVO>> myApplies() {
        return Result.success(musicianApplyService.listMine());
    }

    @PostMapping
    public Result<MusicianApplyVO> apply(@RequestBody @Valid MusicianApplyDTO dto) {
        return Result.success(musicianApplyService.apply(dto));
    }
}
