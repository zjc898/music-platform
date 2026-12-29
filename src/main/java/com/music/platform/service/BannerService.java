package com.music.platform.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.music.platform.dto.BannerDTO;
import com.music.platform.entity.Banner;

import java.util.List;

public interface BannerService extends IService<Banner> {

    /** 公开接口：只返回启用（ON）的轮播图，按 sort 升序 */
    List<Banner> listPublic();

    /** 管理端：返回全部轮播图，按 sort 升序 */
    List<Banner> listAll();

    Banner create(BannerDTO bannerDTO);

    Banner update(Long id, BannerDTO bannerDTO);

    void delete(Long id);
}
