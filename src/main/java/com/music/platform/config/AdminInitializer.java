package com.music.platform.config;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.music.platform.common.constant.BizConstants;
import com.music.platform.entity.User;
import com.music.platform.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class AdminInitializer implements CommandLineRunner {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        ensureAdmin();
        ensureGuest();
    }

    private void ensureAdmin() {
        Long count = userMapper.selectCount(
                new LambdaQueryWrapper<User>().eq(User::getUsername, "admin"));
        if (count != null && count > 0) {
            log.info("管理员账户 admin 已存在，跳过初始化");
            return;
        }

        User admin = new User();
        admin.setUsername("admin");
        admin.setPassword(passwordEncoder.encode("admin123"));
        admin.setNickname("管理员");
        admin.setAvatar("");
        admin.setRole(BizConstants.ROLE_ADMIN);
        admin.setStatus(BizConstants.STATUS_ACTIVE);
        try {
            userMapper.insert(admin);
            log.info("管理员账户初始化完成，用户名：admin");
        } catch (DuplicateKeyException e) {
            log.info("管理员账户 admin 已存在，跳过初始化");
        }
    }

    /**
     * 初始化系统内置游客账号：
     * 角色 GUEST，密码为随机不可用值（只能通过 /api/auth/guest 一键进入，不能用密码登录），
     * 仅可浏览公开页面与试听，不能调用任何 /api/user/** 接口。
     */
    private void ensureGuest() {
        User existing = userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getUsername, BizConstants.GUEST_USERNAME));
        if (existing != null) {
            if (BizConstants.ROLE_GUEST.equals(existing.getRole())) {
                log.info("游客账户 guest 已存在，跳过初始化");
            } else {
                log.warn("用户名 guest 已被其他角色占用，跳过游客账户初始化，请手动处理该账号");
            }
            return;
        }

        User guest = new User();
        guest.setUsername(BizConstants.GUEST_USERNAME);
        guest.setPassword(passwordEncoder.encode(UUID.randomUUID().toString()));
        guest.setNickname(BizConstants.GUEST_NICKNAME);
        guest.setAvatar("");
        guest.setEmail("");
        guest.setPhone("");
        guest.setRole(BizConstants.ROLE_GUEST);
        guest.setStatus(BizConstants.STATUS_ACTIVE);
        try {
            userMapper.insert(guest);
            log.info("游客账户初始化完成，用户名：guest（仅支持一键游客登录）");
        } catch (DuplicateKeyException e) {
            log.info("游客账户 guest 已存在，跳过初始化");
        }
    }
}
