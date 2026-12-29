package com.music.platform.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.music.platform.common.PageResult;
import com.music.platform.dto.CommentDTO;
import com.music.platform.entity.Comment;
import com.music.platform.vo.CommentLikeVO;
import com.music.platform.vo.CommentVO;

public interface CommentService extends IService<Comment> {

    /** 发表评论或回复：新评论默认 PENDING，等待管理员审核 */
    CommentVO create(Long songId, CommentDTO commentDTO);

    /** 删除自己的评论（顶级评论会连同其回复一起删除） */
    void deleteOwn(Long id);

    /** 公开分页：仅 APPROVED 的顶级评论，每条带出已通过审核的回复列表 */
    PageResult<CommentVO> pageBySong(Long songId, long page, long size);

    PageResult<CommentVO> pageForAdmin(long page, long size, String status, Long songId, String keyword);

    void audit(Long id, String status);

    void deleteByAdmin(Long id);

    /** 点赞 / 取消点赞（同一用户对同一评论只保留一条点赞记录） */
    CommentLikeVO toggleLike(Long commentId);
}
