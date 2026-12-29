package com.music.platform.controller;

import com.music.platform.common.BusinessException;
import com.music.platform.common.Result;
import com.music.platform.common.ResultCode;
import com.music.platform.common.UserContext;
import com.music.platform.common.constant.BizConstants;
import com.music.platform.service.FileStorageService;
import com.music.platform.vo.FileVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.Locale;

/**
 * 登录用户通用上传：图片所有登录用户可用；音频仅认证音乐人（或管理员）可上传
 */
@RestController
@RequestMapping("/api/user/files")
@RequiredArgsConstructor
public class UserFileController {

    private final FileStorageService fileStorageService;

    @PostMapping("/upload")
    public Result<FileVO> upload(@RequestParam("file") MultipartFile file,
                                 @RequestParam(defaultValue = "image") String type) {
        String normalized = type == null ? "" : type.trim().toLowerCase(Locale.ROOT);
        if (!"audio".equals(normalized) && !"image".equals(normalized)) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "文件类型只能是 audio 或 image");
        }
        if ("audio".equals(normalized)) {
            String role = UserContext.getRole();
            if (!BizConstants.ROLE_MUSICIAN.equals(role) && !BizConstants.ROLE_ADMIN.equals(role)) {
                throw new BusinessException(ResultCode.FORBIDDEN, "仅认证音乐人可上传音频文件");
            }
        }
        return Result.success(fileStorageService.store(file, normalized));
    }
}
