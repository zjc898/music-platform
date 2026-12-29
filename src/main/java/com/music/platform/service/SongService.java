package com.music.platform.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.music.platform.common.PageResult;
import com.music.platform.dto.AuditDTO;
import com.music.platform.dto.SongDTO;
import com.music.platform.entity.Song;
import com.music.platform.vo.SongVO;

import java.util.Collection;
import java.util.List;

public interface SongService extends IService<Song> {

    PageResult<SongVO> pageForAdmin(long page, long size, String keyword, String genre,
                                    Long artistId, Long albumId, Long categoryId, String status);

    PageResult<SongVO> pageForPublic(long page, long size, String keyword, String genre,
                                     Long artistId, Long albumId, Long categoryId);

    SongVO getForAdmin(Long id);

    SongVO getForPublic(Long id);

    /** 管理员直接创建歌曲（状态直接为 ON） */
    SongVO create(SongDTO songDTO);

    /** 管理员修改歌曲 */
    SongVO update(Long id, SongDTO songDTO);

    void delete(Long id);

    /** 管理员上下架：仅允许 ON / OFF */
    void updateStatus(Long id, String status);

    /** 管理员审核音乐人上传的作品（仅 PENDING 状态可审核） */
    void audit(Long id, AuditDTO auditDTO);

    // ==================== 音乐人端 ====================

    PageResult<SongVO> pageByUploader(long page, long size, String status);

    SongVO getForMusician(Long id);

    /** 音乐人创建作品：状态 PENDING，等待管理员审核 */
    SongVO createByMusician(SongDTO songDTO);

    /** 音乐人修改自己的作品：仅 PENDING / REJECTED 状态可改，保存后重新进入 PENDING */
    SongVO updateByMusician(Long id, SongDTO songDTO);

    /** 音乐人删除自己的作品：仅 PENDING / REJECTED 状态可删 */
    void deleteByMusician(Long id);

    // ==================== 公共查询 / 下载 ====================

    List<String> listGenres();

    List<SongVO> listSongsByIds(Collection<Long> ids);

    /**
     * 按ID批量查询歌曲
     *
     * @param onlyOn true 时只返回已上架（ON）的歌曲
     */
    List<SongVO> listSongsByIds(Collection<Long> ids, boolean onlyOn);

    /** 获取可下载的歌曲：必须已上架且 isDownloadable=1 */
    Song getDownloadable(Long id);

    /** 记录下载：写入 download_record 并累加 download_count */
    void recordDownload(Long id, Long userId);
}
