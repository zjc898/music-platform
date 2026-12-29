package com.music.platform.service;

import com.music.platform.common.BusinessException;
import com.music.platform.common.ResultCode;
import com.music.platform.config.FileProperties;
import com.music.platform.vo.FileVO;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.time.LocalDate;
import java.util.HexFormat;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class FileStorageService {

    private static final String UPLOAD_URL_PREFIX = "/uploads/";
    private static final Set<String> AUDIO_EXTENSIONS = Set.of("mp3", "wav");
    private static final Set<String> IMAGE_EXTENSIONS = Set.of("jpg", "jpeg", "png", "gif", "webp");

    private final FileProperties fileProperties;

    @PostConstruct
    public void init() {
        try {
            Files.createDirectories(uploadRoot());
        } catch (IOException e) {
            throw new IllegalStateException("创建上传目录失败: " + fileProperties.getUploadDir(), e);
        }
    }

    public FileVO store(MultipartFile file, String type) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "上传文件不能为空");
        }
        String normalizedType = type == null ? "" : type.trim().toLowerCase(Locale.ROOT);
        if (!"audio".equals(normalizedType) && !"image".equals(normalizedType)) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "文件类型只能是 audio 或 image");
        }

        String originalName = file.getOriginalFilename();
        if (originalName == null || originalName.isBlank()) {
            originalName = "file";
        }
        String extension = extensionOf(originalName);

        if ("audio".equals(normalizedType)) {
            if (!AUDIO_EXTENSIONS.contains(extension)) {
                throw new BusinessException(ResultCode.BAD_REQUEST, "音频只支持 mp3、wav 格式");
            }
            if (file.getSize() > fileProperties.getAudioMaxSize()) {
                throw new BusinessException(ResultCode.BAD_REQUEST, "音频文件不能超过 50MB");
            }
        } else {
            if (!IMAGE_EXTENSIONS.contains(extension)) {
                throw new BusinessException(ResultCode.BAD_REQUEST, "图片只支持 jpg、jpeg、png、gif、webp 格式");
            }
            if (file.getSize() > fileProperties.getImageMaxSize()) {
                throw new BusinessException(ResultCode.BAD_REQUEST, "图片文件不能超过 5MB");
            }
        }

        LocalDate today = LocalDate.now();
        String relativeDir = normalizedType + "/" + today.getYear() + "/"
                + String.format("%02d", today.getMonthValue());
        Path targetDir = uploadRoot().resolve(relativeDir);
        String storedName = UUID.randomUUID().toString().replace("-", "") + "." + extension;
        Path target = targetDir.resolve(storedName);

        try {
            Files.createDirectories(targetDir);
            try (InputStream inputStream = file.getInputStream()) {
                Files.copy(inputStream, target, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            throw new BusinessException(ResultCode.ERROR, "文件保存失败");
        }

        String url = UPLOAD_URL_PREFIX + relativeDir + "/" + storedName;
        return FileVO.builder()
                .url(url)
                .name(originalName)
                .size(file.getSize())
                .contentType(file.getContentType())
                .build();
    }

    /**
     * 把 /uploads/** 地址解析为上传根目录下的本地文件路径；远程地址或越界路径返回 null
     */
    public Path resolve(String url) {
        if (url == null) {
            return null;
        }
        String path = url.trim();
        int queryIndex = path.indexOf('?');
        if (queryIndex >= 0) {
            path = path.substring(0, queryIndex);
        }
        if (!path.startsWith(UPLOAD_URL_PREFIX)) {
            return null;
        }
        String relative = path.substring(UPLOAD_URL_PREFIX.length());
        if (relative.isBlank()) {
            return null;
        }
        Path root = uploadRoot();
        try {
            Path target = root.resolve(relative).normalize();
            return target.startsWith(root) ? target : null;
        } catch (Exception e) {
            return null;
        }
    }

    /** 计算本地文件 MD5；文件不存在或计算出错返回 null */
    public String md5(Path path) {
        if (path == null) {
            return null;
        }
        try (InputStream in = Files.newInputStream(path)) {
            MessageDigest digest = MessageDigest.getInstance("MD5");
            byte[] buffer = new byte[8192];
            int read;
            while ((read = in.read(buffer)) > 0) {
                digest.update(buffer, 0, read);
            }
            return HexFormat.of().formatHex(digest.digest());
        } catch (Exception e) {
            return null;
        }
    }

    public long fileSize(Path path) {
        if (path == null) {
            return 0L;
        }
        try {
            return Files.size(path);
        } catch (IOException e) {
            return 0L;
        }
    }

    /** 删除 /uploads/** 下的本地文件（远程链接忽略），失败不抛异常 */
    public void deleteByUrl(String url) {
        Path path = resolve(url);
        if (path == null) {
            return;
        }
        try {
            Files.deleteIfExists(path);
        } catch (IOException ignored) {
            // 删除失败不影响主流程
        }
    }

    private Path uploadRoot() {
        return Paths.get(fileProperties.getUploadDir()).toAbsolutePath().normalize();
    }

    private String extensionOf(String fileName) {
        int index = fileName.lastIndexOf('.');
        if (index < 0 || index == fileName.length() - 1) {
            return "";
        }
        return fileName.substring(index + 1).toLowerCase(Locale.ROOT);
    }
}
