package com.music.platform.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.music.platform.common.BusinessException;
import com.music.platform.common.ResultCode;
import com.music.platform.common.UserContext;
import com.music.platform.common.constant.BizConstants;
import com.music.platform.dto.RatingDTO;
import com.music.platform.entity.Rating;
import com.music.platform.entity.Song;
import com.music.platform.mapper.RatingMapper;
import com.music.platform.mapper.SongMapper;
import com.music.platform.service.RatingService;
import com.music.platform.vo.RatingVO;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class RatingServiceImpl extends ServiceImpl<RatingMapper, Rating> implements RatingService {

    private final RatingMapper ratingMapper;
    private final SongMapper songMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public RatingVO rate(Long songId, RatingDTO ratingDTO) {
        Long userId = requireUserId();
        Song song = songMapper.selectById(songId);
        if (song == null || !BizConstants.STATUS_ON.equals(song.getStatus())) {
            throw new BusinessException(ResultCode.NOT_FOUND, "歌曲不存在或已下架");
        }

        Integer score = ratingDTO.getScore();
        Rating rating = findMine(userId, songId);
        if (rating == null) {
            rating = new Rating();
            rating.setUserId(userId);
            rating.setSongId(songId);
            rating.setScore(score);
            try {
                ratingMapper.insert(rating);
            } catch (DuplicateKeyException e) {
                // 并发首次评分：改为更新已存在的记录
                rating = findMine(userId, songId);
                if (rating == null) {
                    throw e;
                }
                rating.setScore(score);
                ratingMapper.updateById(rating);
            }
        } else {
            rating.setScore(score);
            ratingMapper.updateById(rating);
        }

        return buildVO(songId, score);
    }

    @Override
    public RatingVO getMine(Long songId) {
        Long userId = requireUserId();
        Rating rating = findMine(userId, songId);
        return buildVO(songId, rating == null ? null : rating.getScore());
    }

    @Override
    public void remove(Long songId) {
        Long userId = requireUserId();
        ratingMapper.delete(new LambdaQueryWrapper<Rating>()
                .eq(Rating::getUserId, userId)
                .eq(Rating::getSongId, songId));
    }

    private Rating findMine(Long userId, Long songId) {
        return ratingMapper.selectOne(new LambdaQueryWrapper<Rating>()
                .eq(Rating::getUserId, userId)
                .eq(Rating::getSongId, songId));
    }

    private RatingVO buildVO(Long songId, Integer score) {
        Long count = ratingMapper.selectCount(new LambdaQueryWrapper<Rating>()
                .eq(Rating::getSongId, songId));
        return RatingVO.builder()
                .songId(songId)
                .score(score)
                .averageScore(ratingMapper.selectAverageScore(songId))
                .ratingCount(count == null ? 0L : count)
                .build();
    }

    private Long requireUserId() {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }
        return userId;
    }
}
