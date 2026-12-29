package com.music.platform.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.music.platform.common.BusinessException;
import com.music.platform.common.PageResult;
import com.music.platform.common.ResultCode;
import com.music.platform.common.UserContext;
import com.music.platform.common.constant.BizConstants;
import com.music.platform.dto.AuditDTO;
import com.music.platform.dto.MusicianApplyDTO;
import com.music.platform.entity.Artist;
import com.music.platform.entity.MusicianApply;
import com.music.platform.entity.User;
import com.music.platform.mapper.ArtistMapper;
import com.music.platform.mapper.MusicianApplyMapper;
import com.music.platform.mapper.UserMapper;
import com.music.platform.service.MessageService;
import com.music.platform.service.MusicianApplyService;
import com.music.platform.vo.MusicianApplyVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MusicianApplyServiceImpl implements MusicianApplyService {

    private final MusicianApplyMapper applyMapper;
    private final UserMapper userMapper;
    private final ArtistMapper artistMapper;
    private final MessageService messageService;

    @Override
    public MusicianApplyVO apply(MusicianApplyDTO dto) {
        Long userId = requireUserId();
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }
        if (!BizConstants.ROLE_USER.equals(user.getRole())) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "当前账号无需申请音乐人认证");
        }
        Long pending = applyMapper.selectCount(new LambdaQueryWrapper<MusicianApply>()
                .eq(MusicianApply::getUserId, userId)
                .eq(MusicianApply::getStatus, BizConstants.STATUS_PENDING));
        if (pending != null && pending > 0) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "已有待审核的申请，请耐心等待");
        }

        MusicianApply apply = new MusicianApply();
        apply.setUserId(userId);
        apply.setArtistName(dto.getArtistName().trim());
        apply.setRealName(dto.getRealName() == null ? "" : dto.getRealName().trim());
        apply.setIntro(dto.getIntro() == null ? "" : dto.getIntro().trim());
        apply.setProofUrl(dto.getProofUrl() == null ? "" : dto.getProofUrl().trim());
        apply.setStatus(BizConstants.STATUS_PENDING);
        apply.setRejectReason("");
        applyMapper.insert(apply);

        MusicianApply saved = applyMapper.selectById(apply.getId());
        return toVO(saved == null ? apply : saved, user, null);
    }

    @Override
    public List<MusicianApplyVO> listMine() {
        Long userId = requireUserId();
        User user = userMapper.selectById(userId);
        List<MusicianApply> applies = applyMapper.selectList(new LambdaQueryWrapper<MusicianApply>()
                .eq(MusicianApply::getUserId, userId)
                .orderByDesc(MusicianApply::getId));
        if (applies.isEmpty()) {
            return Collections.emptyList();
        }
        Set<Long> reviewerIds = applies.stream()
                .map(MusicianApply::getReviewedBy)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        Map<Long, User> reviewerMap = loadUsers(reviewerIds);
        return applies.stream()
                .map(apply -> toVO(apply, user, reviewerMap.get(apply.getReviewedBy())))
                .toList();
    }

    @Override
    public PageResult<MusicianApplyVO> pageForAdmin(long page, long size, String status) {
        Page<MusicianApply> pageParam = new Page<>(Math.max(page, 1), Math.min(Math.max(size, 1), 100));
        LambdaQueryWrapper<MusicianApply> wrapper = new LambdaQueryWrapper<MusicianApply>()
                .eq(status != null && !status.isBlank(), MusicianApply::getStatus, status)
                .orderByDesc(MusicianApply::getId);
        Page<MusicianApply> result = applyMapper.selectPage(pageParam, wrapper);
        if (result.getRecords().isEmpty()) {
            return PageResult.of(result, Collections.emptyList());
        }

        Set<Long> userIds = new HashSet<>();
        for (MusicianApply apply : result.getRecords()) {
            userIds.add(apply.getUserId());
            if (apply.getReviewedBy() != null) {
                userIds.add(apply.getReviewedBy());
            }
        }
        Map<Long, User> userMap = loadUsers(userIds);
        List<MusicianApplyVO> records = result.getRecords().stream()
                .map(apply -> toVO(apply, userMap.get(apply.getUserId()), userMap.get(apply.getReviewedBy())))
                .toList();
        return PageResult.of(result, records);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void audit(Long id, AuditDTO dto) {
        Long reviewerId = requireUserId();
        MusicianApply apply = applyMapper.selectById(id);
        if (apply == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "申请不存在");
        }
        if (!BizConstants.STATUS_PENDING.equals(apply.getStatus())) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "该申请已审核，不能重复处理");
        }

        LocalDateTime now = LocalDateTime.now();
        User applicant = userMapper.selectById(apply.getUserId());
        if (applicant == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "申请人不存在");
        }

        if (Boolean.TRUE.equals(dto.getPass())) {
            apply.setStatus(BizConstants.STATUS_APPROVED);
            apply.setRejectReason("");
            apply.setReviewedBy(reviewerId);
            apply.setReviewedAt(now);
            applyMapper.updateById(apply);

            // 升级角色为音乐人
            if (!BizConstants.ROLE_MUSICIAN.equals(applicant.getRole())) {
                applicant.setRole(BizConstants.ROLE_MUSICIAN);
                userMapper.updateById(applicant);
            }
            // 创建歌手档案（一个账号只绑定一个歌手档案）
            Long artistCount = artistMapper.selectCount(new LambdaQueryWrapper<Artist>()
                    .eq(Artist::getUserId, applicant.getId()));
            if (artistCount == null || artistCount == 0) {
                Artist artist = new Artist();
                artist.setUserId(applicant.getId());
                artist.setName(apply.getArtistName());
                artist.setAvatar("");
                artist.setIntro(apply.getIntro());
                artist.setStatus(BizConstants.STATUS_ACTIVE);
                artistMapper.insert(artist);
            }
            messageService.sendSystemMessage(applicant.getId(), BizConstants.MSG_AUDIT,
                    "音乐人认证通过",
                    "恭喜！你的音乐人认证已通过，现在可以上传并管理自己的作品了。");
        } else {
            String reason = dto.getReason() == null ? "" : dto.getReason().trim();
            if (reason.isBlank()) {
                throw new BusinessException(ResultCode.BAD_REQUEST, "驳回申请时请填写驳回原因");
            }
            apply.setStatus(BizConstants.STATUS_REJECTED);
            apply.setRejectReason(reason);
            apply.setReviewedBy(reviewerId);
            apply.setReviewedAt(now);
            applyMapper.updateById(apply);

            messageService.sendSystemMessage(applicant.getId(), BizConstants.MSG_AUDIT,
                    "音乐人认证未通过",
                    "很遗憾，你的音乐人认证申请未通过，原因：" + reason);
        }
    }

    private Map<Long, User> loadUsers(Set<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return Collections.emptyMap();
        }
        return userMapper.selectBatchIds(ids).stream()
                .collect(Collectors.toMap(User::getId, Function.identity()));
    }

    private MusicianApplyVO toVO(MusicianApply apply, User applicant, User reviewer) {
        return MusicianApplyVO.builder()
                .id(apply.getId())
                .userId(apply.getUserId())
                .username(applicant == null ? null : applicant.getUsername())
                .nickname(applicant == null ? null : applicant.getNickname())
                .artistName(apply.getArtistName())
                .realName(apply.getRealName())
                .intro(apply.getIntro())
                .proofUrl(apply.getProofUrl())
                .status(apply.getStatus())
                .rejectReason(apply.getRejectReason())
                .reviewedBy(apply.getReviewedBy())
                .reviewerName(reviewer == null ? null : reviewer.getUsername())
                .reviewedAt(apply.getReviewedAt())
                .createdAt(apply.getCreatedAt())
                .updatedAt(apply.getUpdatedAt())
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
