package com.music.platform.controller;

import com.music.platform.common.BusinessException;
import com.music.platform.common.ResultCode;
import com.music.platform.common.UserContext;
import com.music.platform.entity.Song;
import com.music.platform.service.FileStorageService;
import com.music.platform.service.SongService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;

/**
 * 授权下载：仅已上架且 isDownloadable=1 的歌曲可下载（需要登录）
 */
@RestController
@RequestMapping("/api/user/songs")
@RequiredArgsConstructor
public class UserDownloadController {

    private final SongService songService;
    private final FileStorageService fileStorageService;

    @GetMapping("/{id}/download")
    public ResponseEntity<Resource> download(@PathVariable Long id) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }
        Song song = songService.getDownloadable(id);
        Path local = fileStorageService.resolve(song.getFileUrl());

        if (local != null && Files.exists(local)) {
            songService.recordDownload(id, userId);
            String extension = extensionWithDot(song.getFileUrl());
            String filename = safeFilename(song.getTitle()) + extension;
            ContentDisposition disposition = ContentDisposition.attachment()
                    .filename(filename, StandardCharsets.UTF_8)
                    .build();
            return ResponseEntity.ok()
                    .contentType(audioMediaType(extension))
                    .header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
                    .contentLength(fileStorageService.fileSize(local))
                    .body(new FileSystemResource(local));
        }

        // 远程音频（如演示用示例 MP3）：记录下载后直接 302 跳转
        String url = song.getFileUrl();
        if (url != null && (url.startsWith("http://") || url.startsWith("https://"))) {
            songService.recordDownload(id, userId);
            return ResponseEntity.<Resource>status(HttpStatus.FOUND)
                    .location(URI.create(url))
                    .build();
        }
        throw new BusinessException(ResultCode.NOT_FOUND, "音频文件不存在");
    }

    private String extensionWithDot(String url) {
        if (url == null) {
            return ".mp3";
        }
        String clean = url;
        int query = clean.indexOf('?');
        if (query >= 0) {
            clean = clean.substring(0, query);
        }
        int slash = clean.lastIndexOf('/');
        int dot = clean.lastIndexOf('.');
        if (dot > slash && dot < clean.length() - 1) {
            String ext = clean.substring(dot).toLowerCase(Locale.ROOT);
            if (ext.length() <= 6) {
                return ext;
            }
        }
        return ".mp3";
    }

    private String safeFilename(String title) {
        if (title == null || title.isBlank()) {
            return "song";
        }
        return title.replaceAll("[\\\\/:*?\"<>|\\r\\n]", "_").trim();
    }

    private MediaType audioMediaType(String extension) {
        return switch (extension) {
            case ".wav" -> MediaType.parseMediaType("audio/wav");
            case ".mp3" -> MediaType.parseMediaType("audio/mpeg");
            default -> MediaType.APPLICATION_OCTET_STREAM;
        };
    }
}
