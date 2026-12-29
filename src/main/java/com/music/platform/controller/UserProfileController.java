package com.music.platform.controller;

import com.music.platform.common.Result;
import com.music.platform.dto.ChangePasswordDTO;
import com.music.platform.dto.UpdateProfileDTO;
import com.music.platform.service.UserService;
import com.music.platform.vo.UserVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserProfileController {

    private final UserService userService;

    @PutMapping("/profile")
    public Result<UserVO> updateProfile(@RequestBody @Valid UpdateProfileDTO updateProfileDTO) {
        return Result.success(userService.updateProfile(updateProfileDTO));
    }

    @PutMapping("/password")
    public Result<Void> changePassword(@RequestBody @Valid ChangePasswordDTO changePasswordDTO) {
        userService.changePassword(changePasswordDTO);
        return Result.success();
    }
}
