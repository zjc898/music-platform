package com.music.platform.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.music.platform.dto.RatingDTO;
import com.music.platform.entity.Rating;
import com.music.platform.vo.RatingVO;

public interface RatingService extends IService<Rating> {

    RatingVO rate(Long songId, RatingDTO ratingDTO);

    RatingVO getMine(Long songId);

    void remove(Long songId);
}
