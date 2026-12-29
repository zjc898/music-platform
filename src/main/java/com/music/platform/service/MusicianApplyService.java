package com.music.platform.service;

import com.music.platform.common.PageResult;
import com.music.platform.dto.AuditDTO;
import com.music.platform.dto.MusicianApplyDTO;
import com.music.platform.vo.MusicianApplyVO;

import java.util.List;

public interface MusicianApplyService {

    MusicianApplyVO apply(MusicianApplyDTO dto);

    List<MusicianApplyVO> listMine();

    PageResult<MusicianApplyVO> pageForAdmin(long page, long size, String status);

    /** 审核申请：通过则升级为 MUSICIAN 并创建歌手档案；驳回需填写原因 */
    void audit(Long id, AuditDTO dto);
}
