package com.music.platform.controller;

import com.music.platform.common.PageResult;
import com.music.platform.common.Result;
import com.music.platform.dto.AuditDTO;
import com.music.platform.service.MusicianApplyService;
import com.music.platform.vo.MusicianApplyVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/musician-applies")
@RequiredArgsConstructor
public class AdminMusicianApplyController {

    private final MusicianApplyService musicianApplyService;

    @GetMapping
    public Result<PageResult<MusicianApplyVO>> page(@RequestParam(defaultValue = "1") long page,
                                                    @RequestParam(defaultValue = "10") long size,
                                                    @RequestParam(required = false) String status) {
        return Result.success(musicianApplyService.pageForAdmin(page, size, status));
    }

    @PatchMapping("/{id}/audit")
    public Result<Void> audit(@PathVariable Long id, @RequestBody @Valid AuditDTO auditDTO) {
        musicianApplyService.audit(id, auditDTO);
        return Result.success();
    }
}
