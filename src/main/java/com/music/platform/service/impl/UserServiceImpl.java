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
import com.music.platform.dto.ChangePasswordDTO;
import com.music.platform.dto.LoginDTO;
import com.music.platform.dto.RegisterDTO;
import com.music.platform.dto.UpdateProfileDTO;
import com.music.platform.entity.User;
import com.music.platform.mapper.UserMapper;
import com.music.platform.service.CaptchaService;
import com.music.platform.service.UserService;
import com.music.platform.utils.JwtUtil;
import com.music.platform.vo.LoginVO;
import com.music.platform.vo.UserVO;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final CaptchaService captchaService;

    @Override
    public LoginVO login(LoginDTO loginDTO) {
        if (!captchaService.verify(loginDTO.getCaptchaId(), loginDTO.getCaptchaCode())) {
            throw new BusinessException(ResultCode.CAPTCHA_ERROR);
        }

        User user = userMapper.selectOne(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, loginDTO.getUsername()));
        if (user == null || !passwordEncoder.matches(loginDTO.getPassword(), user.getPassword())) {
            throw new BusinessException(ResultCode.USERNAME_OR_PASSWORD_ERROR);
        }
        if (!BizConstants.STATUS_ACTIVE.equals(user.getStatus())) {
            throw new BusinessException(ResultCode.USER_DISABLED);
        }

        LocalDateTime now = LocalDateTime.now();
        userMapper.update(null, new LambdaUpdateWrapper<User>()
                .eq(User::getId, user.getId())
                .set(User::getLastLoginAt, now));
        user.setLastLoginAt(now);

        String token = jwtUtil.generateToken(user);
        return LoginVO.builder()
                .token(token)
                .tokenType("Bearer")
                .expiresIn(jwtUtil.getExpireSeconds())
                .userId(user.getId())
                .username(user.getUsername())
                .nickname(user.getNickname())
                .avatar(user.getAvatar())
                .role(user.getRole())
                .build();
    }

    @Override
    public LoginVO guestLogin() {
        User guest = getOrCreateGuest();
        if (!BizConstants.STATUS_ACTIVE.equals(guest.getStatus())) {
            throw new BusinessException(ResultCode.USER_DISABLED, "游客模式暂不可用，请登录正式账号");
        }
        String token = jwtUtil.generateToken(guest);
        return LoginVO.builder()
                .token(token)
                .tokenType("Bearer")
                .expiresIn(jwtUtil.getExpireSeconds())
                .userId(guest.getId())
                .username(guest.getUsername())
                .nickname(guest.getNickname())
                .avatar(guest.getAvatar())
                .role(guest.getRole())
                .build();
    }

    private User getOrCreateGuest() {
        User guest = findGuest();
        if (guest != null) {
            return guest;
        }
        synchronized (this) {
            guest = findGuest();
            if (guest != null) {
                return guest;
            }
            User created = new User();
            created.setUsername(BizConstants.GUEST_USERNAME);
            // 随机不可用密码：游客只能通过一键游客登录进入
            created.setPassword(passwordEncoder.encode(java.util.UUID.randomUUID().toString()));
            created.setNickname(BizConstants.GUEST_NICKNAME);
            created.setAvatar("");
            created.setEmail("");
            created.setPhone("");
            created.setRole(BizConstants.ROLE_GUEST);
            created.setStatus(BizConstants.STATUS_ACTIVE);
            try {
                userMapper.insert(created);
            } catch (DuplicateKeyException e) {
                // 并发首次创建：继续查询已存在的记录
            }
            guest = findGuest();
            if (guest == null) {
                throw new BusinessException(ResultCode.ERROR, "游客账户初始化失败");
            }
            return guest;
        }
    }

    private User findGuest() {
        User user = userMapper.selectOne(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, BizConstants.GUEST_USERNAME));
        if (user != null && !BizConstants.ROLE_GUEST.equals(user.getRole())) {
            throw new BusinessException(ResultCode.ERROR, "游客账号配置异常，请联系管理员");
        }
        return user;
    }

    @Override
    public UserVO register(RegisterDTO registerDTO) {
        String username = registerDTO.getUsername().trim();
        if (BizConstants.GUEST_USERNAME.equalsIgnoreCase(username)
                || BizConstants.ROLE_ADMIN.equalsIgnoreCase(username)) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "该用户名为系统保留，请更换");
        }
        Long count = userMapper.selectCount(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, username));
        if (count != null && count > 0) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "用户名已存在");
        }

        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(registerDTO.getPassword()));
        String nickname = registerDTO.getNickname();
        user.setNickname(nickname == null || nickname.isBlank() ? username : nickname.trim());
        user.setAvatar("");
        user.setEmail("");
        user.setPhone("");
        user.setRole(BizConstants.ROLE_USER);
        user.setStatus(BizConstants.STATUS_ACTIVE);

        try {
            userMapper.insert(user);
        } catch (DuplicateKeyException e) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "用户名已存在");
        }
        User saved = userMapper.selectById(user.getId());
        return toVO(saved == null ? user : saved);
    }

    @Override
    public UserVO getCurrentUser() {
        return toVO(requireCurrentUser());
    }

    @Override
    public UserVO updateProfile(UpdateProfileDTO updateProfileDTO) {
        User user = requireCurrentUser();

        if (updateProfileDTO.getNickname() != null) {
            if (updateProfileDTO.getNickname().isBlank()) {
                throw new BusinessException(ResultCode.BAD_REQUEST, "昵称不能为空");
            }
            user.setNickname(updateProfileDTO.getNickname().trim());
        }
        if (updateProfileDTO.getAvatar() != null) {
            user.setAvatar(updateProfileDTO.getAvatar().trim());
        }
        if (updateProfileDTO.getEmail() != null) {
            user.setEmail(updateProfileDTO.getEmail().trim());
        }
        if (updateProfileDTO.getPhone() != null) {
            user.setPhone(updateProfileDTO.getPhone().trim());
        }

        userMapper.updateById(user);
        return toVO(user);
    }

    @Override
    public void changePassword(ChangePasswordDTO changePasswordDTO) {
        User user = requireCurrentUser();

        if (!passwordEncoder.matches(changePasswordDTO.getOldPassword(), user.getPassword())) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "原密码错误");
        }
        if (changePasswordDTO.getOldPassword().equals(changePasswordDTO.getNewPassword())) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "新密码不能与原密码相同");
        }

        user.setPassword(passwordEncoder.encode(changePasswordDTO.getNewPassword()));
        userMapper.updateById(user);
    }

    @Override
    public PageResult<UserVO> pageForAdmin(long page, long size, String keyword, String role, String status) {
        Page<User> pageParam = new Page<>(Math.max(page, 1), Math.min(Math.max(size, 1), 100));
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();

        if (keyword != null && !keyword.isBlank()) {
            wrapper.and(w -> w.like(User::getUsername, keyword)
                    .or()
                    .like(User::getNickname, keyword));
        }
        if (role != null && !role.isBlank()) {
            wrapper.eq(User::getRole, role);
        }
        if (status != null && !status.isBlank()) {
            wrapper.eq(User::getStatus, status);
        }
        wrapper.orderByDesc(User::getId);

        Page<User> result = userMapper.selectPage(pageParam, wrapper);
        return PageResult.of(result, result.getRecords().stream().map(this::toVO).toList());
    }

    @Override
    public void updateStatus(Long id, String status) {
        if (!BizConstants.STATUS_ACTIVE.equals(status) && !BizConstants.STATUS_DISABLED.equals(status)) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "用户状态只能是 ACTIVE 或 DISABLED");
        }
        if (id.equals(UserContext.getUserId())) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "不能修改自己的账户状态");
        }

        User user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "用户不存在");
        }
        if (BizConstants.ROLE_ADMIN.equals(user.getRole())) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "不能修改管理员账户状态");
        }

        user.setStatus(status);
        userMapper.updateById(user);
    }

    private User requireCurrentUser() {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }
        return user;
    }

    private UserVO toVO(User user) {
        return UserVO.builder()
                .id(user.getId())
                .username(user.getUsername())
                .nickname(user.getNickname())
                .avatar(user.getAvatar())
                .email(user.getEmail())
                .phone(user.getPhone())
                .role(user.getRole())
                .status(user.getStatus())
                .lastLoginAt(user.getLastLoginAt())
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .build();
    }
}
