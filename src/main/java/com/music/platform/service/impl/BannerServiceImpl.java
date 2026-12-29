package com.music.platform.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.music.platform.common.BusinessException;
import com.music.platform.common.ResultCode;
import com.music.platform.common.constant.BizConstants;
import com.music.platform.dto.BannerDTO;
import com.music.platform.entity.Banner;
import com.music.platform.entity.Song;
import com.music.platform.mapper.BannerMapper;
import com.music.platform.mapper.SongMapper;
import com.music.platform.service.BannerService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BannerServiceImpl extends ServiceImpl<BannerMapper, Banner> implements BannerService {

    private static final String LINK_NONE = "NONE";
    private static final String LINK_SONG = "SONG";
    private static final String LINK_URL = "URL";

    private final BannerMapper bannerMapper;
    private final SongMapper songMapper;

    @Override
    public List<Banner> listPublic() {
        return bannerMapper.selectList(new LambdaQueryWrapper<Banner>()
                .eq(Banner::getStatus, BizConstants.STATUS_ON)
                .orderByAsc(Banner::getSort)
                .orderByAsc(Banner::getId));
    }

    @Override
    public List<Banner> listAll() {
        return bannerMapper.selectList(new LambdaQueryWrapper<Banner>()
                .orderByAsc(Banner::getSort)
                .orderByAsc(Banner::getId));
    }

    @Override
    public Banner create(BannerDTO bannerDTO) {
        Banner banner = new Banner();
        apply(banner, bannerDTO, LINK_NONE, BizConstants.STATUS_ON);
        bannerMapper.insert(banner);
        return bannerMapper.selectById(banner.getId());
    }

    @Override
    public Banner update(Long id, BannerDTO bannerDTO) {
        Banner banner = requireBanner(id);
        apply(banner, bannerDTO, banner.getLinkType(), banner.getStatus());
        bannerMapper.updateById(banner);
        return bannerMapper.selectById(id);
    }

    @Override
    public void delete(Long id) {
        requireBanner(id);
        bannerMapper.deleteById(id);
    }

    private Banner requireBanner(Long id) {
        Banner banner = id == null ? null : bannerMapper.selectById(id);
        if (banner == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "轮播图不存在");
        }
        return banner;
    }

    private void apply(Banner banner, BannerDTO dto, String defaultLinkType, String defaultStatus) {
        String imageUrl = dto.getImageUrl() == null ? "" : dto.getImageUrl().trim();
        if (imageUrl.isEmpty()) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "图片地址不能为空");
        }
        banner.setTitle(dto.getTitle() == null ? "" : dto.getTitle().trim());
        banner.setImageUrl(imageUrl);

        String linkType = normalizeLinkType(dto.getLinkType(), defaultLinkType);
        banner.setLinkType(linkType);
        switch (linkType) {
            case LINK_SONG -> {
                Long linkId = dto.getLinkId();
                if (linkId == null) {
                    throw new BusinessException(ResultCode.BAD_REQUEST, "跳转歌曲不能为空");
                }
                Song song = songMapper.selectById(linkId);
                if (song == null) {
                    throw new BusinessException(ResultCode.BAD_REQUEST, "关联的歌曲不存在");
                }
                banner.setLinkId(linkId);
                banner.setLinkUrl("");
            }
            case LINK_URL -> {
                String linkUrl = dto.getLinkUrl() == null ? "" : dto.getLinkUrl().trim();
                if (linkUrl.isEmpty()) {
                    throw new BusinessException(ResultCode.BAD_REQUEST, "外部链接不能为空");
                }
                if (!linkUrl.startsWith("http://") && !linkUrl.startsWith("https://")) {
                    throw new BusinessException(ResultCode.BAD_REQUEST, "外部链接需以 http:// 或 https:// 开头");
                }
                banner.setLinkId(null);
                banner.setLinkUrl(linkUrl);
            }
            default -> {
                banner.setLinkId(null);
                banner.setLinkUrl("");
            }
        }

        banner.setSort(dto.getSort() == null ? 0 : dto.getSort());
        banner.setStatus(normalizeStatus(dto.getStatus(), defaultStatus));
    }

    private String normalizeLinkType(String linkType, String defaultLinkType) {
        if (linkType == null || linkType.isBlank()) {
            return defaultLinkType == null || defaultLinkType.isBlank() ? LINK_NONE : defaultLinkType;
        }
        String value = linkType.trim().toUpperCase();
        if (!LINK_NONE.equals(value) && !LINK_SONG.equals(value) && !LINK_URL.equals(value)) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "跳转类型只能是 NONE / SONG / URL");
        }
        return value;
    }

    private String normalizeStatus(String status, String defaultStatus) {
        if (status == null || status.isBlank()) {
            return defaultStatus == null || defaultStatus.isBlank() ? BizConstants.STATUS_ON : defaultStatus;
        }
        String value = status.trim().toUpperCase();
        if (!BizConstants.STATUS_ON.equals(value) && !BizConstants.STATUS_OFF.equals(value)) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "轮播图状态只能是 ON 或 OFF");
        }
        return value;
    }
}
