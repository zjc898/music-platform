package com.music.platform.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.music.platform.common.BusinessException;
import com.music.platform.common.ResultCode;
import com.music.platform.common.constant.BizConstants;
import com.music.platform.dto.PasswordResetCodeDTO;
import com.music.platform.dto.PasswordResetDTO;
import com.music.platform.entity.User;
import com.music.platform.mapper.UserMapper;
import com.music.platform.service.CaptchaService;
import com.music.platform.service.PasswordResetService;
import com.music.platform.vo.PasswordResetVO;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
public class PasswordResetServiceImpl implements PasswordResetService {

    /** 重置码有效期：10 分钟 */
    private static final long CODE_EXPIRE_MILLIS = 10 * 60_000L;
    private static final long CODE_EXPIRE_SECONDS = CODE_EXPIRE_MILLIS / 1000;
    /** 同一账号 60 秒内不可重复获取 */
    private static final long RESEND_INTERVAL_MILLIS = 60_000L;
    /** 连续输错 5 次后重置码作废 */
    private static final int MAX_ATTEMPTS = 5;
    private static final SecureRandom RANDOM = new SecureRandom();

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final CaptchaService captchaService;

    /** key = username */
    private final Map<String, ResetCodeEntry> codeStore = new ConcurrentHashMap<>();
    /** key = username，记录最近一次成功下发重置码的时间，用于频控 */
    private final Map<String, Long> lastRequestAt = new ConcurrentHashMap<>();

    @Override
    public PasswordResetVO requestResetCode(PasswordResetCodeDTO dto) {
        if (!captchaService.verify(dto.getCaptchaId(), dto.getCaptchaCode())) {
            throw new BusinessException(ResultCode.CAPTCHA_ERROR);
        }

        String username = normalize(dto.getUsername());
        if (username.isEmpty()) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "用户名不能为空");
        }

        User user = findUser(username);
        ensureResettable(user);

        long now = System.currentTimeMillis();
        Long last = lastRequestAt.get(username);
        if (last != null && now - last < RESEND_INTERVAL_MILLIS) {
            long waitSeconds = Math.max(1, (RESEND_INTERVAL_MILLIS - (now - last) + 999) / 1000);
            throw new BusinessException(ResultCode.BAD_REQUEST,
                    "重置码获取过于频繁，请 " + waitSeconds + " 秒后再试");
        }

        String code = String.format("%06d", RANDOM.nextInt(1_000_000));
        codeStore.put(username, new ResetCodeEntry(code, now + CODE_EXPIRE_MILLIS));
        lastRequestAt.put(username, now);

        return PasswordResetVO.builder()
                .username(username)
                .demoCode(code)
                .expireSeconds(CODE_EXPIRE_SECONDS)
                .maskedEmail(maskEmail(user.getEmail()))
                .build();
    }

    @Override
    public void resetPassword(PasswordResetDTO dto) {
        String username = normalize(dto.getUsername());
        String code = normalize(dto.getCode());
        String newPassword = dto.getNewPassword() == null ? "" : dto.getNewPassword();

        if (username.isEmpty() || code.isEmpty()) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "用户名和重置码不能为空");
        }
        if (newPassword.length() < 6 || newPassword.length() > 50) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "新密码长度需要在 6 到 50 个字符之间");
        }

        User user = findUser(username);
        ensureResettable(user);

        long now = System.currentTimeMillis();
        ResetCodeEntry entry = codeStore.get(username);
        if (entry == null) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "重置码不存在或已失效，请重新获取");
        }
        if (entry.expireAt() < now) {
            codeStore.remove(username, entry);
            throw new BusinessException(ResultCode.BAD_REQUEST, "重置码已过期，请重新获取");
        }
        if (entry.attempts() >= MAX_ATTEMPTS) {
            codeStore.remove(username, entry);
            throw new BusinessException(ResultCode.BAD_REQUEST, "重置码错误次数过多，请重新获取");
        }
        if (!entry.code().equals(code)) {
            int attempts = entry.attempts() + 1;
            if (attempts >= MAX_ATTEMPTS) {
                codeStore.remove(username, entry);
                throw new BusinessException(ResultCode.BAD_REQUEST, "重置码错误次数过多，请重新获取");
            }
            codeStore.put(username, new ResetCodeEntry(entry.code(), entry.expireAt(), attempts));
            throw new BusinessException(ResultCode.BAD_REQUEST,
                    "重置码错误，还可尝试 " + (MAX_ATTEMPTS - attempts) + " 次");
        }

        // 校验通过：重置码一次性使用，立即失效
        codeStore.remove(username, entry);

        userMapper.update(null, new LambdaUpdateWrapper<User>()
                .eq(User::getId, user.getId())
                .set(User::getPassword, passwordEncoder.encode(newPassword)));
    }

    private User findUser(String username) {
        User user = userMapper.selectOne(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, username));
        if (user == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "该用户名尚未注册");
        }
        return user;
    }

    private void ensureResettable(User user) {
        if (BizConstants.ROLE_GUEST.equals(user.getRole())) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "游客账号不支持找回密码");
        }
        if (!BizConstants.STATUS_ACTIVE.equals(user.getStatus())) {
            throw new BusinessException(ResultCode.USER_DISABLED, "账户已被禁用，无法重置密码");
        }
    }

    private String normalize(String value) {
        return value == null ? "" : value.trim();
    }

    private String maskEmail(String email) {
        if (email == null || email.isBlank()) {
            return "";
        }
        String value = email.trim();
        int at = value.indexOf('@');
        if (at <= 0) {
            return value.charAt(0) + "***";
        }
        return value.charAt(0) + "***" + value.substring(at);
    }

    private record ResetCodeEntry(String code, long expireAt, int attempts) {
        ResetCodeEntry(String code, long expireAt) {
            this(code, expireAt, 0);
        }
    }
}
