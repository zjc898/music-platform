package com.music.platform.controller;

import com.music.platform.common.Result;
import com.music.platform.dto.CommentDTO;
import com.music.platform.service.CommentService;
import com.music.platform.vo.CommentLikeVO;
import com.music.platform.vo.CommentVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserCommentController {

    private final CommentService commentService;

    @PostMapping("/songs/{songId}/comments")
    public Result<CommentVO> create(@PathVariable Long songId,
                                    @RequestBody @Valid CommentDTO commentDTO) {
        return Result.success(commentService.create(songId, commentDTO));
    }

    @DeleteMapping("/comments/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        commentService.deleteOwn(id);
        return Result.success();
    }

    /** 点赞 / 取消点赞（切换） */
    @PostMapping("/comments/{id}/like")
    public Result<CommentLikeVO> toggleLike(@PathVariable Long id) {
        return Result.success(commentService.toggleLike(id));
    }
}
