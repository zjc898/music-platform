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
import com.music.platform.dto.AuditDTO;
import com.music.platform.dto.SongDTO;
import com.music.platform.entity.Album;
import com.music.platform.entity.Artist;
import com.music.platform.entity.Category;
import com.music.platform.entity.DownloadRecord;
import com.music.platform.entity.Song;
import com.music.platform.entity.SongTag;
import com.music.platform.entity.Tag;
import com.music.platform.entity.User;
import com.music.platform.mapper.AlbumMapper;
import com.music.platform.mapper.ArtistMapper;
import com.music.platform.mapper.CategoryMapper;
import com.music.platform.mapper.DownloadRecordMapper;
import com.music.platform.mapper.RatingMapper;
import com.music.platform.mapper.SongMapper;
import com.music.platform.mapper.SongTagMapper;
import com.music.platform.mapper.TagMapper;
import com.music.platform.mapper.UserMapper;
import com.music.platform.service.FileStorageService;
import com.music.platform.service.MessageService;
import com.music.platform.service.SongService;
import com.music.platform.vo.SongVO;
import com.music.platform.vo.TagVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SongServiceImpl extends ServiceImpl<SongMapper, Song> implements SongService {

    private final SongMapper songMapper;
    private final ArtistMapper artistMapper;
    private final AlbumMapper albumMapper;
    private final CategoryMapper categoryMapper;
    private final RatingMapper ratingMapper;
    private final SongTagMapper songTagMapper;
    private final TagMapper tagMapper;
    private final UserMapper userMapper;
    private final DownloadRecordMapper downloadRecordMapper;
    private final FileStorageService fileStorageService;
    private final MessageService messageService;

    // ==================== 分页查询 ====================

    @Override
    public PageResult<SongVO> pageForAdmin(long page, long size, String keyword, String genre,
                                           Long artistId, Long albumId, Long categoryId, String status) {
        return page(page, size, keyword, genre, artistId, albumId, categoryId, status, false);
    }

    @Override
    public PageResult<SongVO> pageForPublic(long page, long size, String keyword, String genre,
                                            Long artistId, Long albumId, Long categoryId) {
        return page(page, size, keyword, genre, artistId, albumId, categoryId, BizConstants.STATUS_ON, true);
    }

    private PageResult<SongVO> page(long page, long size, String keyword, String genre,
                                    Long artistId, Long albumId, Long categoryId, String status, boolean publicOnly) {
        Page<Song> pageParam = new Page<>(Math.max(page, 1), Math.min(Math.max(size, 1), 100));
        LambdaQueryWrapper<Song> wrapper = new LambdaQueryWrapper<>();

        if (publicOnly) {
            wrapper.eq(Song::getStatus, BizConstants.STATUS_ON);
        } else if (status != null && !status.isBlank()) {
            wrapper.eq(Song::getStatus, status);
        }

        if (keyword != null && !keyword.isBlank()) {
            String kw = keyword.trim();
            List<Long> artistIds = artistMapper.selectList(new LambdaQueryWrapper<Artist>()
                            .select(Artist::getId)
                            .like(Artist::getName, kw))
                    .stream()
                    .map(Artist::getId)
                    .toList();
            wrapper.and(w -> {
                w.like(Song::getTitle, kw);
                if (!artistIds.isEmpty()) {
                    w.or().in(Song::getArtistId, artistIds);
                }
            });
        }

        if (genre != null && !genre.isBlank()) {
            wrapper.eq(Song::getGenre, genre.trim());
        }
        if (categoryId != null) {
            wrapper.eq(Song::getCategoryId, categoryId);
        }
        if (artistId != null) {
            wrapper.eq(Song::getArtistId, artistId);
        }
        if (albumId != null) {
            wrapper.eq(Song::getAlbumId, albumId);
        }

        if (publicOnly) {
            wrapper.orderByDesc(Song::getPlayCount).orderByDesc(Song::getId);
        } else {
            wrapper.orderByDesc(Song::getId);
        }

        Page<Song> result = songMapper.selectPage(pageParam, wrapper);
        return PageResult.of(result, toVOList(result.getRecords()));
    }

    @Override
    public SongVO getForAdmin(Long id) {
        return toVO(requireSong(id));
    }

    @Override
    public SongVO getForPublic(Long id) {
        Song song = songMapper.selectById(id);
        if (song == null || !BizConstants.STATUS_ON.equals(song.getStatus())) {
            throw new BusinessException(ResultCode.NOT_FOUND, "歌曲不存在或已下架");
        }
        return toVO(song);
    }

    // ==================== 管理员操作 ====================

    @Override
    @Transactional(rollbackFor = Exception.class)
    public SongVO create(SongDTO songDTO) {
        Song song = new Song();
        song.setPlayCount(0L);
        song.setDownloadCount(0L);
        song.setIsDownloadable(0);
        apply(song, songDTO, null, false);
        song.setStatus(BizConstants.STATUS_ON);
        song.setRejectReason("");
        song.setUploaderId(null);
        song.setAuditedBy(UserContext.getUserId());
        song.setAuditedAt(LocalDateTime.now());
        songMapper.insert(song);
        replaceSongTags(song.getId(), songDTO.getTagIds());
        return getForAdmin(song.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public SongVO update(Long id, SongDTO songDTO) {
        Song song = requireSong(id);
        String oldFile = song.getFileUrl();
        String oldCover = song.getCoverUrl();
        apply(song, songDTO, null, false);
        songMapper.updateById(song);
        if (songDTO.getTagIds() != null) {
            replaceSongTags(id, songDTO.getTagIds());
        }
        cleanupReplacedFiles(oldFile, song.getFileUrl(), oldCover, song.getCoverUrl());
        return getForAdmin(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        Song song = requireSong(id);
        songMapper.deleteById(id);
        fileStorageService.deleteByUrl(song.getFileUrl());
        fileStorageService.deleteByUrl(song.getCoverUrl());
    }

    @Override
    public void updateStatus(Long id, String status) {
        if (!BizConstants.STATUS_ON.equals(status) && !BizConstants.STATUS_OFF.equals(status)) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "状态只能是 ON 或 OFF");
        }
        Song song = songMapper.selectById(id);
        if (song == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "歌曲不存在");
        }
        songMapper.update(null, new LambdaUpdateWrapper<Song>()
                .eq(Song::getId, id)
                .set(Song::getStatus, status));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void audit(Long id, AuditDTO auditDTO) {
        Song song = requireSong(id);
        if (!BizConstants.STATUS_PENDING.equals(song.getStatus())) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "只有待审核的作品可以审核");
        }
        boolean pass = Boolean.TRUE.equals(auditDTO.getPass());
        if (pass) {
            song.setStatus(BizConstants.STATUS_ON);
            song.setRejectReason("");
        } else {
            String reason = auditDTO.getReason() == null ? "" : auditDTO.getReason().trim();
            if (reason.isBlank()) {
                throw new BusinessException(ResultCode.BAD_REQUEST, "驳回作品时请填写驳回原因");
            }
            song.setStatus(BizConstants.STATUS_REJECTED);
            song.setRejectReason(reason);
        }
        song.setAuditedBy(UserContext.getUserId());
        song.setAuditedAt(LocalDateTime.now());
        songMapper.updateById(song);

        if (song.getUploaderId() != null) {
            if (pass) {
                messageService.sendSystemMessage(song.getUploaderId(), BizConstants.MSG_AUDIT,
                        "作品审核通过", "你的作品《" + song.getTitle() + "》已通过审核并上架。");
            } else {
                messageService.sendSystemMessage(song.getUploaderId(), BizConstants.MSG_AUDIT,
                        "作品审核未通过", "你的作品《" + song.getTitle() + "》未通过审核，原因：" + song.getRejectReason());
            }
        }
    }

    // ==================== 音乐人端 ====================

    @Override
    public PageResult<SongVO> pageByUploader(long page, long size, String status) {
        Long userId = requireUserId();
        Page<Song> pageParam = new Page<>(Math.max(page, 1), Math.min(Math.max(size, 1), 100));
        LambdaQueryWrapper<Song> wrapper = new LambdaQueryWrapper<Song>()
                .eq(Song::getUploaderId, userId)
                .eq(status != null && !status.isBlank(), Song::getStatus, status)
                .orderByDesc(Song::getId);
        Page<Song> result = songMapper.selectPage(pageParam, wrapper);
        return PageResult.of(result, toVOList(result.getRecords()));
    }

    @Override
    public SongVO getForMusician(Long id) {
        return toVO(requireOwnSong(id, requireUserId()));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public SongVO createByMusician(SongDTO songDTO) {
        Long userId = requireUserId();
        Artist artist = requireArtist(userId);
        Song song = new Song();
        song.setPlayCount(0L);
        song.setDownloadCount(0L);
        song.setIsDownloadable(0);
        apply(song, songDTO, artist.getId(), true);
        song.setStatus(BizConstants.STATUS_PENDING);
        song.setRejectReason("");
        song.setUploaderId(userId);
        song.setAuditedBy(null);
        song.setAuditedAt(null);
        songMapper.insert(song);
        replaceSongTags(song.getId(), songDTO.getTagIds());
        return toVO(requireSong(song.getId()));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public SongVO updateByMusician(Long id, SongDTO songDTO) {
        Long userId = requireUserId();
        Song song = requireOwnSong(id, userId);
        if (!BizConstants.STATUS_PENDING.equals(song.getStatus())
                && !BizConstants.STATUS_REJECTED.equals(song.getStatus())) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "只有待审核或已驳回的作品可以修改");
        }
        Artist artist = requireArtist(userId);
        String oldFile = song.getFileUrl();
        String oldCover = song.getCoverUrl();
        apply(song, songDTO, artist.getId(), true);
        song.setStatus(BizConstants.STATUS_PENDING);
        song.setRejectReason("");
        songMapper.updateById(song);
        // 清空上一次审核信息（updateById 不会写入 null 字段，这里显式置空）
        songMapper.update(null, new LambdaUpdateWrapper<Song>()
                .eq(Song::getId, id)
                .set(Song::getAuditedBy, null)
                .set(Song::getAuditedAt, null));
        if (songDTO.getTagIds() != null) {
            replaceSongTags(id, songDTO.getTagIds());
        }
        cleanupReplacedFiles(oldFile, song.getFileUrl(), oldCover, song.getCoverUrl());
        return toVO(requireSong(id));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteByMusician(Long id) {
        Long userId = requireUserId();
        Song song = requireOwnSong(id, userId);
        if (!BizConstants.STATUS_PENDING.equals(song.getStatus())
                && !BizConstants.STATUS_REJECTED.equals(song.getStatus())) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "只有待审核或已驳回的作品可以删除");
        }
        songMapper.deleteById(id);
        fileStorageService.deleteByUrl(song.getFileUrl());
        fileStorageService.deleteByUrl(song.getCoverUrl());
    }

    // ==================== 公共查询 / 下载 ====================

    @Override
    public List<String> listGenres() {
        return songMapper.selectGenres();
    }

    @Override
    public List<SongVO> listSongsByIds(Collection<Long> ids) {
        return listSongsByIds(ids, false);
    }

    @Override
    public List<SongVO> listSongsByIds(Collection<Long> ids, boolean onlyOn) {
        if (ids == null || ids.isEmpty()) {
            return Collections.emptyList();
        }
        Map<Long, Song> songMap = songMapper.selectBatchIds(ids).stream()
                .collect(Collectors.toMap(Song::getId, Function.identity()));
        List<Song> ordered = ids.stream()
                .map(songMap::get)
                .filter(Objects::nonNull)
                .filter(song -> !onlyOn || BizConstants.STATUS_ON.equals(song.getStatus()))
                .toList();
        return toVOList(ordered);
    }

    @Override
    public Song getDownloadable(Long id) {
        Song song = songMapper.selectById(id);
        if (song == null || !BizConstants.STATUS_ON.equals(song.getStatus())) {
            throw new BusinessException(ResultCode.NOT_FOUND, "歌曲不存在或已下架");
        }
        if (song.getIsDownloadable() == null || song.getIsDownloadable() != 1) {
            throw new BusinessException(ResultCode.FORBIDDEN, "该歌曲未授权下载");
        }
        return song;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void recordDownload(Long id, Long userId) {
        getDownloadable(id);
        DownloadRecord record = new DownloadRecord();
        record.setUserId(userId);
        record.setSongId(id);
        downloadRecordMapper.insert(record);
        songMapper.update(null, new LambdaUpdateWrapper<Song>()
                .eq(Song::getId, id)
                .setSql("download_count = download_count + 1"));
    }

    // ==================== 私有辅助方法 ====================

    private Song requireSong(Long id) {
        Song song = songMapper.selectById(id);
        if (song == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "歌曲不存在");
        }
        return song;
    }

    private Song requireOwnSong(Long id, Long uploaderId) {
        Song song = songMapper.selectById(id);
        if (song == null || !Objects.equals(song.getUploaderId(), uploaderId)) {
            throw new BusinessException(ResultCode.NOT_FOUND, "作品不存在");
        }
        return song;
    }

    private Artist requireArtist(Long userId) {
        Artist artist = artistMapper.selectOne(new LambdaQueryWrapper<Artist>()
                .eq(Artist::getUserId, userId));
        if (artist == null) {
            throw new BusinessException(ResultCode.FORBIDDEN, "请先完成音乐人认证");
        }
        return artist;
    }

    private Long requireUserId() {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }
        return userId;
    }

    /**
     * 把 DTO 字段写入实体（不负责状态、上传人等由各处自行设置）
     *
     * @param forcedArtistId 非空时强制使用该歌手（音乐人端）
     * @param albumMustBelong 是否要求专辑必须属于该歌手（音乐人端）
     */
    private void apply(Song song, SongDTO dto, Long forcedArtistId, boolean albumMustBelong) {
        Long artistId = forcedArtistId != null ? forcedArtistId : dto.getArtistId();
        validateReference(artistId, dto.getAlbumId(), albumMustBelong);

        song.setTitle(dto.getTitle().trim());
        song.setArtistId(artistId);
        song.setAlbumId(dto.getAlbumId());
        resolveCategory(song, dto.getCategoryId(), dto.getGenre());

        if (dto.getDuration() != null) {
            song.setDuration(dto.getDuration());
        } else if (song.getDuration() == null) {
            song.setDuration(0);
        }
        song.setFileUrl(dto.getFileUrl().trim());
        if (dto.getCoverUrl() != null) {
            song.setCoverUrl(dto.getCoverUrl().trim());
        } else if (song.getCoverUrl() == null) {
            song.setCoverUrl("");
        }
        if (dto.getLyrics() != null) {
            song.setLyrics(dto.getLyrics());
        }
        if (dto.getIsDownloadable() != null) {
            song.setIsDownloadable(dto.getIsDownloadable());
        } else if (song.getIsDownloadable() == null) {
            song.setIsDownloadable(0);
        }

        applyFileMeta(song);
    }

    private void validateReference(Long artistId, Long albumId, boolean albumMustBelong) {
        if (artistId != null && artistMapper.selectById(artistId) == null) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "歌手不存在");
        }
        if (albumId != null) {
            Album album = albumMapper.selectById(albumId);
            if (album == null) {
                throw new BusinessException(ResultCode.BAD_REQUEST, "专辑不存在");
            }
            if (albumMustBelong && !Objects.equals(album.getArtistId(), artistId)) {
                throw new BusinessException(ResultCode.BAD_REQUEST, "专辑不属于当前音乐人");
            }
        }
    }

    /**
     * 分类解析：categoryId 优先；否则按 genre 文本匹配已有分类；均无则保留原始 genre 文本
     */
    private void resolveCategory(Song song, Long categoryId, String genreText) {
        if (categoryId != null) {
            Category category = categoryMapper.selectById(categoryId);
            if (category == null) {
                throw new BusinessException(ResultCode.BAD_REQUEST, "分类不存在");
            }
            if (!BizConstants.STATUS_ON.equals(category.getStatus())) {
                throw new BusinessException(ResultCode.BAD_REQUEST, "分类已停用");
            }
            song.setCategoryId(category.getId());
            song.setGenre(category.getName());
            return;
        }
        String genre = genreText == null ? "" : genreText.trim();
        song.setGenre(genre);
        if (genre.isEmpty()) {
            song.setCategoryId(null);
            return;
        }
        Category category = categoryMapper.selectOne(new LambdaQueryWrapper<Category>()
                .eq(Category::getName, genre));
        song.setCategoryId(category == null ? null : category.getId());
        if (category != null) {
            song.setGenre(category.getName());
        }
    }

    /**
     * 本地 /uploads/ 音频：计算 MD5 与大小，并做重复上传校验；远程地址则清空 MD5 与大小
     */
    private void applyFileMeta(Song song) {
        Path local = fileStorageService.resolve(song.getFileUrl());
        if (local == null || !Files.exists(local)) {
            song.setFileMd5(null);
            song.setFileSize(0L);
            return;
        }
        String md5 = fileStorageService.md5(local);
        if (md5 == null) {
            song.setFileMd5(null);
            song.setFileSize(0L);
            return;
        }
        Long duplicate = songMapper.selectCount(new LambdaQueryWrapper<Song>()
                .eq(Song::getFileMd5, md5)
                .ne(song.getId() != null, Song::getId, song.getId()));
        if (duplicate != null && duplicate > 0) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "检测到重复上传的音频文件");
        }
        song.setFileMd5(md5);
        song.setFileSize(fileStorageService.fileSize(local));
    }

    private void cleanupReplacedFiles(String oldFile, String newFile, String oldCover, String newCover) {
        if (oldFile != null && !oldFile.equals(newFile)) {
            fileStorageService.deleteByUrl(oldFile);
        }
        if (oldCover != null && !oldCover.equals(newCover)) {
            fileStorageService.deleteByUrl(oldCover);
        }
    }

    private void replaceSongTags(Long songId, List<Long> tagIds) {
        songTagMapper.delete(new LambdaQueryWrapper<SongTag>().eq(SongTag::getSongId, songId));
        if (tagIds == null || tagIds.isEmpty()) {
            return;
        }
        Set<Long> distinctIds = new LinkedHashSet<>();
        for (Long tagId : tagIds) {
            if (tagId != null) {
                distinctIds.add(tagId);
            }
        }
        if (distinctIds.isEmpty()) {
            return;
        }
        List<Tag> tags = tagMapper.selectBatchIds(distinctIds);
        if (tags.size() != distinctIds.size()) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "存在无效的标签");
        }
        for (Long tagId : distinctIds) {
            SongTag relation = new SongTag();
            relation.setSongId(songId);
            relation.setTagId(tagId);
            songTagMapper.insert(relation);
        }
    }

    private SongVO toVO(Song song) {
        return toVOList(List.of(song)).get(0);
    }

    private List<SongVO> toVOList(List<Song> songs) {
        if (songs.isEmpty()) {
            return Collections.emptyList();
        }
        Set<Long> artistIds = songs.stream().map(Song::getArtistId).filter(Objects::nonNull).collect(Collectors.toSet());
        Set<Long> albumIds = songs.stream().map(Song::getAlbumId).filter(Objects::nonNull).collect(Collectors.toSet());
        Set<Long> categoryIds = songs.stream().map(Song::getCategoryId).filter(Objects::nonNull).collect(Collectors.toSet());
        Set<Long> uploaderIds = songs.stream().map(Song::getUploaderId).filter(Objects::nonNull).collect(Collectors.toSet());
        Set<Long> songIds = songs.stream().map(Song::getId).filter(Objects::nonNull).collect(Collectors.toSet());

        Map<Long, Artist> artistMap = artistIds.isEmpty() ? Collections.emptyMap()
                : artistMapper.selectBatchIds(artistIds).stream().collect(Collectors.toMap(Artist::getId, Function.identity()));
        Map<Long, Album> albumMap = albumIds.isEmpty() ? Collections.emptyMap()
                : albumMapper.selectBatchIds(albumIds).stream().collect(Collectors.toMap(Album::getId, Function.identity()));
        Map<Long, Category> categoryMap = categoryIds.isEmpty() ? Collections.emptyMap()
                : categoryMapper.selectBatchIds(categoryIds).stream().collect(Collectors.toMap(Category::getId, Function.identity()));
        Map<Long, User> uploaderMap = uploaderIds.isEmpty() ? Collections.emptyMap()
                : userMapper.selectBatchIds(uploaderIds).stream().collect(Collectors.toMap(User::getId, Function.identity()));

        Map<Long, Map<String, Object>> ratingStatMap = ratingMapper.selectStats(songIds).stream()
                .collect(Collectors.toMap(
                        row -> ((Number) row.get("songId")).longValue(),
                        Function.identity()));

        List<SongTag> relations = songIds.isEmpty() ? Collections.emptyList()
                : songTagMapper.selectList(new LambdaQueryWrapper<SongTag>().in(SongTag::getSongId, songIds));
        Set<Long> tagIds = relations.stream().map(SongTag::getTagId).collect(Collectors.toSet());
        Map<Long, Tag> tagMap = tagIds.isEmpty() ? Collections.emptyMap()
                : tagMapper.selectBatchIds(tagIds).stream().collect(Collectors.toMap(Tag::getId, Function.identity()));
        Map<Long, List<TagVO>> songTagsMap = relations.stream().collect(Collectors.groupingBy(
                SongTag::getSongId,
                Collectors.mapping(rel -> {
                    Tag tag = tagMap.get(rel.getTagId());
                    return tag == null ? null : TagVO.builder().id(tag.getId()).name(tag.getName()).build();
                }, Collectors.filtering(Objects::nonNull, Collectors.toList()))));

        return songs.stream().map(song -> {
            Artist artist = song.getArtistId() == null ? null : artistMap.get(song.getArtistId());
            Album album = song.getAlbumId() == null ? null : albumMap.get(song.getAlbumId());
            Category category = song.getCategoryId() == null ? null : categoryMap.get(song.getCategoryId());
            User uploader = song.getUploaderId() == null ? null : uploaderMap.get(song.getUploaderId());
            Map<String, Object> ratingStat = ratingStatMap.get(song.getId());
            Double averageScore = ratingStat == null || ratingStat.get("averageScore") == null
                    ? null : ((Number) ratingStat.get("averageScore")).doubleValue();
            Long ratingCount = ratingStat == null || ratingStat.get("ratingCount") == null
                    ? 0L : ((Number) ratingStat.get("ratingCount")).longValue();
            List<TagVO> tags = new ArrayList<>(songTagsMap.getOrDefault(song.getId(), Collections.emptyList()));
            return SongVO.builder()
                    .id(song.getId())
                    .title(song.getTitle())
                    .artistId(song.getArtistId())
                    .artistName(artist == null ? null : artist.getName())
                    .albumId(song.getAlbumId())
                    .albumName(album == null ? null : album.getTitle())
                    .categoryId(song.getCategoryId())
                    .categoryName(category == null ? null : category.getName())
                    .genre(song.getGenre())
                    .duration(song.getDuration())
                    .fileUrl(song.getFileUrl())
                    .fileMd5(song.getFileMd5())
                    .fileSize(song.getFileSize())
                    .coverUrl(song.getCoverUrl())
                    .lyrics(song.getLyrics())
                    .isDownloadable(song.getIsDownloadable())
                    .playCount(song.getPlayCount() == null ? 0L : song.getPlayCount())
                    .downloadCount(song.getDownloadCount() == null ? 0L : song.getDownloadCount())
                    .averageScore(averageScore)
                    .ratingCount(ratingCount)
                    .tags(tags)
                    .status(song.getStatus())
                    .rejectReason(song.getRejectReason())
                    .uploaderId(song.getUploaderId())
                    .uploaderName(uploader == null ? null
                            : (uploader.getNickname() == null || uploader.getNickname().isBlank()
                            ? uploader.getUsername() : uploader.getNickname()))
                    .auditedBy(song.getAuditedBy())
                    .auditedAt(song.getAuditedAt())
                    .createdAt(song.getCreatedAt())
                    .updatedAt(song.getUpdatedAt())
                    .build();
        }).toList();
    }
}
