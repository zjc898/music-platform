package com.music.platform.controller;

import com.music.platform.common.PageResult;
import com.music.platform.common.Result;
import com.music.platform.entity.Artist;
import com.music.platform.entity.Banner;
import com.music.platform.entity.Category;
import com.music.platform.entity.Tag;
import com.music.platform.service.AlbumService;
import com.music.platform.service.ArtistService;
import com.music.platform.service.BannerService;
import com.music.platform.service.CategoryService;
import com.music.platform.service.PlaylistService;
import com.music.platform.service.SongService;
import com.music.platform.service.TagService;
import com.music.platform.vo.AlbumVO;
import com.music.platform.vo.PlaylistDetailVO;
import com.music.platform.vo.PlaylistVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/public")
@RequiredArgsConstructor
public class PublicCatalogController {

    private final ArtistService artistService;
    private final AlbumService albumService;
    private final BannerService bannerService;
    private final SongService songService;
    private final CategoryService categoryService;
    private final TagService tagService;
    private final PlaylistService playlistService;

    @GetMapping("/artists")
    public Result<List<Artist>> artists() {
        return Result.success(artistService.listAll());
    }

    @GetMapping("/albums")
    public Result<List<AlbumVO>> albums(@RequestParam(required = false) Long artistId) {
        return Result.success(albumService.listByArtist(artistId));
    }

    /** 旧版流派列表（兼容保留） */
    @GetMapping("/genres")
    public Result<List<String>> genres() {
        return Result.success(songService.listGenres());
    }

    @GetMapping("/categories")
    public Result<List<Category>> categories() {
        return Result.success(categoryService.listPublic());
    }

    @GetMapping("/tags")
    public Result<List<Tag>> tags() {
        return Result.success(tagService.listAll());
    }

    @GetMapping("/banners")
    public Result<List<Banner>> banners() {
        return Result.success(bannerService.listPublic());
    }

    @GetMapping("/playlists")
    public Result<PageResult<PlaylistVO>> playlists(@RequestParam(defaultValue = "1") long page,
                                                    @RequestParam(defaultValue = "10") long size,
                                                    @RequestParam(required = false) String keyword) {
        return Result.success(playlistService.pagePublic(page, size, keyword));
    }

    @GetMapping("/playlists/{id}")
    public Result<PlaylistDetailVO> playlistDetail(@PathVariable Long id) {
        return Result.success(playlistService.detail(id));
    }
}
