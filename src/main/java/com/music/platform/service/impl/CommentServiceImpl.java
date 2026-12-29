package com.music.platform.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.music.platform.common.BusinessException;
import com.music.platform.common.PageResult;
import com.music.platform.common.ResultCode;
import com.music.platform.common.UserContext;
import com.music.platform.common.constant.BizConstants;
import com.music.platform.dto.CommentDTO;
import com.music.platform.entity.Comment;
import com.music.platform.entity.CommentLike;
import com.music.platform.entity.Song;
import com.music.platform.entity.User;
import com.music.platform.mapper.CommentLikeMapper;
import com.music.platform.mapper.CommentMapper;
import com.music.platform.mapper.SongMapper;
import com.music.platform.mapper.UserMapper;
import com.music.platform.service.CommentService;
import com.music.platform.vo.CommentLikeVO;
import com.music.platform.vo.CommentVO;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CommentServiceImpl extends ServiceImpl<CommentMapper, Comment> implements CommentService {

    private final CommentMapper commentMapper;
    private final CommentLikeMapper commentLikeMapper;
    private final SongMapper songMapper;
    private final UserMapper userMapper;

    @Override
    public CommentVO create(Long songId, CommentDTO commentDTO) {
        Long userId = requireUserId();
        Song song = songMapper.selectById(songId);
        if (song == null || !BizConstants.STATUS_ON.equals(song.getStatus())) {
            throw new BusinessException(ResultCode.NOT_FOUND, "歌曲不存在或已下架");
        }

        long parentId = commentDTO.getParentId() == null ? 0L : commentDTO.getParentId();
        if (parentId < 0) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "父评论ID不正确");
        }
        if (parentId > 0) {
            Comment parent = commentMapper.selectById(parentId);
            if (parent == null || !Objects.equals(parent.getSongId(), songId)
                    || !BizConstants.STATUS_APPROVED.equals(parent.getStatus())) {
                throw new BusinessException(ResultCode.BAD_REQUEST, "回复的评论不存在或未通过审核");
            }
            // 楼中楼只保留两级：回复某个回复时统一挂到其顶级评论下
            if (parent.getParentId() != null && parent.getParentId() > 0) {
                parentId = parent.getParentId();
            }
        }

        Comment comment = new Comment();
        comment.setUserId(userId);
        comment.setSongId(songId);
        comment.setParentId(parentId);
        comment.setContent(commentDTO.getContent().trim());
        comment.setStatus(BizConstants.STATUS_PENDING);
        comment.setLikeCount(0);
        commentMapper.insert(comment);

        Comment saved = commentMapper.selectById(comment.getId());
        return toVOList(List.of(saved == null ? comment : saved), false).get(0);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteOwn(Long id) {
        Long userId = requireUserId();
        Comment comment = commentMapper.selectById(id);
        if (comment == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "评论不存在");
        }
        if (!userId.equals(comment.getUserId())) {
            throw new BusinessException(ResultCode.FORBIDDEN, "只能删除自己的评论");
        }
        deleteWithReplies(id);
    }

    @Override
    public PageResult<CommentVO> pageBySong(Long songId, long page, long size) {
        Song song = songMapper.selectById(songId);
        if (song == null || !BizConstants.STATUS_ON.equals(song.getStatus())) {
            throw new BusinessException(ResultCode.NOT_FOUND, "歌曲不存在或已下架");
        }

        Page<Comment> pageParam = new Page<>(Math.max(page, 1), Math.min(Math.max(size, 1), 100));
        Page<Comment> result = commentMapper.selectPage(pageParam,
                new LambdaQueryWrapper<Comment>()
                        .eq(Comment::getSongId, songId)
                        .eq(Comment::getParentId, 0L)
                        .eq(Comment::getStatus, BizConstants.STATUS_APPROVED)
                        .orderByDesc(Comment::getId));
        return PageResult.of(result, toVOList(result.getRecords(), true));
    }

    @Override
    public PageResult<CommentVO> pageForAdmin(long page, long size, String status, Long songId, String keyword) {
        Page<Comment> pageParam = new Page<>(Math.max(page, 1), Math.min(Math.max(size, 1), 100));
        LambdaQueryWrapper<Comment> wrapper = new LambdaQueryWrapper<>();

        if (status != null && !status.isBlank()) {
            wrapper.eq(Comment::getStatus, status);
        }
        if (songId != null) {
            wrapper.eq(Comment::getSongId, songId);
        }
        if (keyword != null && !keyword.isBlank()) {
            String kw = keyword.trim();
            List<Long> userIds = userMapper.selectList(new LambdaQueryWrapper<User>()
                            .select(User::getId)
                            .and(w -> w.like(User::getUsername, kw)
                                    .or()
                                    .like(User::getNickname, kw)))
                    .stream()
                    .map(User::getId)
                    .toList();
            wrapper.and(w -> {
                w.like(Comment::getContent, kw);
                if (!userIds.isEmpty()) {
                    w.or().in(Comment::getUserId, userIds);
                }
            });
        }
        wrapper.orderByDesc(Comment::getId);

        Page<Comment> result = commentMapper.selectPage(pageParam, wrapper);
        return PageResult.of(result, toVOList(result.getRecords(), false));
    }

    @Override
    public void audit(Long id, String status) {
        if (!BizConstants.STATUS_APPROVED.equals(status) && !BizConstants.STATUS_REJECTED.equals(status)) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "审核状态只能是 APPROVED 或 REJECTED");
        }
        Comment comment = requireComment(id);
        comment.setStatus(status);
        commentMapper.updateById(comment);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteByAdmin(Long id) {
        requireComment(id);
        deleteWithReplies(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CommentLikeVO toggleLike(Long commentId) {
        Long userId = requireUserId();
        Comment comment = commentMapper.selectById(commentId);
        if (comment == null || !BizConstants.STATUS_APPROVED.equals(comment.getStatus())) {
            throw new BusinessException(ResultCode.NOT_FOUND, "评论不存在或未通过审核");
        }

        CommentLike existing = commentLikeMapper.selectOne(new LambdaQueryWrapper<CommentLike>()
                .eq(CommentLike::getCommentId, commentId)
                .eq(CommentLike::getUserId, userId));
        boolean liked;
        if (existing != null) {
            commentLikeMapper.deleteById(existing.getId());
            commentMapper.update(null, new LambdaUpdateWrapper<Comment>()
                    .eq(Comment::getId, commentId)
                    .setSql("like_count = GREATEST(like_count - 1, 0)"));
            liked = false;
        } else {
            CommentLike like = new CommentLike();
            like.setCommentId(commentId);
            like.setUserId(userId);
            try {
                commentLikeMapper.insert(like);
            } catch (DuplicateKeyException ignored) {
                // 并发重复点赞，按已点赞处理
            }
            commentMapper.update(null, new LambdaUpdateWrapper<Comment>()
                    .eq(Comment::getId, commentId)
                    .setSql("like_count = like_count + 1"));
            liked = true;
        }

        Comment latest = commentMapper.selectById(commentId);
        int likeCount = latest == null || latest.getLikeCount() == null ? 0 : latest.getLikeCount();
        return CommentLikeVO.builder()
                .commentId(commentId)
                .liked(liked)
                .likeCount(likeCount)
                .build();
    }

    private Comment requireComment(Long id) {
        Comment comment = commentMapper.selectById(id);
        if (comment == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "评论不存在");
        }
        return comment;
    }

    private void deleteWithReplies(Long id) {
        // 先删回复，再删主评论（comment_like 由外键级联删除）
        commentMapper.delete(new LambdaQueryWrapper<Comment>().eq(Comment::getParentId, id));
        commentMapper.deleteById(id);
    }

    private Long requireUserId() {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }
        return userId;
    }

    /**
     * 组装评论 VO
     *
     * @param withReplies true 时：comments 为顶级评论，查询并挂载各自已通过审核的回复
     */
    private List<CommentVO> toVOList(List<Comment> comments, boolean withReplies) {
        if (comments.isEmpty()) {
            return Collections.emptyList();
        }
        List<Comment> replies = new ArrayList<>();
        if (withReplies) {
            List<Long> parentIds = comments.stream()
                    .map(Comment::getId)
                    .filter(Objects::nonNull)
                    .toList();
            if (!parentIds.isEmpty()) {
                replies = commentMapper.selectList(new LambdaQueryWrapper<Comment>()
                        .in(Comment::getParentId, parentIds)
                        .eq(Comment::getStatus, BizConstants.STATUS_APPROVED)
                        .orderByAsc(Comment::getId));
            }
        }

        List<Comment> all = new ArrayList<>(comments.size() + replies.size());
        all.addAll(comments);
        all.addAll(replies);

        Set<Long> userIds = all.stream().map(Comment::getUserId).filter(Objects::nonNull).collect(Collectors.toSet());
        Set<Long> songIds = all.stream().map(Comment::getSongId).filter(Objects::nonNull).collect(Collectors.toSet());
        Set<Long> commentIds = all.stream().map(Comment::getId).filter(Objects::nonNull).collect(Collectors.toSet());

        Map<Long, User> userMap = userIds.isEmpty() ? Collections.emptyMap()
                : userMapper.selectBatchIds(userIds).stream().collect(Collectors.toMap(User::getId, Function.identity()));
        Map<Long, Song> songMap = songIds.isEmpty() ? Collections.emptyMap()
                : songMapper.selectBatchIds(songIds).stream().collect(Collectors.toMap(Song::getId, Function.identity()));

        Set<Long> likedCommentIds = Collections.emptySet();
        Long currentUserId = UserContext.getUserId();
        if (currentUserId != null && !commentIds.isEmpty()) {
            likedCommentIds = commentLikeMapper.selectList(new LambdaQueryWrapper<CommentLike>()
                            .eq(CommentLike::getUserId, currentUserId)
                            .in(CommentLike::getCommentId, commentIds))
                    .stream()
                    .map(CommentLike::getCommentId)
                    .collect(Collectors.toSet());
        }

        Set<Long> finalLiked = likedCommentIds;
        Map<Long, List<CommentVO>> repliesMap = replies.stream()
                .collect(Collectors.groupingBy(
                        Comment::getParentId,
                        Collectors.mapping(reply -> buildVO(reply, userMap, songMap, finalLiked, Collections.emptyList()),
                                Collectors.toList())));

        return comments.stream()
                .map(comment -> buildVO(comment, userMap, songMap, finalLiked,
                        repliesMap.getOrDefault(comment.getId(), Collections.emptyList())))
                .toList();
    }

    private CommentVO buildVO(Comment comment, Map<Long, User> userMap, Map<Long, Song> songMap,
                              Set<Long> likedCommentIds, List<CommentVO> replies) {
        User user = userMap.get(comment.getUserId());
        Song song = songMap.get(comment.getSongId());
        return CommentVO.builder()
                .id(comment.getId())
                .userId(comment.getUserId())
                .username(user == null ? null : user.getUsername())
                .nickname(user == null ? null : user.getNickname())
                .avatar(user == null ? null : user.getAvatar())
                .songId(comment.getSongId())
                .songTitle(song == null ? null : song.getTitle())
                .parentId(comment.getParentId() == null ? 0L : comment.getParentId())
                .content(comment.getContent())
                .status(comment.getStatus())
                .likeCount(comment.getLikeCount() == null ? 0 : comment.getLikeCount())
                .likedByMe(likedCommentIds.contains(comment.getId()))
                .replies(replies)
                .createdAt(comment.getCreatedAt())
                .build();
    }
}
