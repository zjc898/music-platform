package com.music.platform.service.impl;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.music.platform.common.BusinessException;
import com.music.platform.dto.PasswordResetCodeDTO;
import com.music.platform.dto.PasswordResetDTO;
import com.music.platform.entity.User;
import com.music.platform.mapper.UserMapper;
import com.music.platform.service.CaptchaService;
import com.music.platform.vo.PasswordResetVO;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class PasswordResetServiceImplTest {

    private UserMapper userMapper;
    private CaptchaService captchaService;
    private BCryptPasswordEncoder passwordEncoder;
    private PasswordResetServiceImpl service;
    private User user;

    @BeforeAll
    static void initMybatisPlusLambdaCache() {
        MapperBuilderAssistant assistant = new MapperBuilderAssistant(new MybatisConfiguration(), "");
        TableInfoHelper.initTableInfo(assistant, User.class);
    }

    @BeforeEach
    void setUp() {
        userMapper = mock(UserMapper.class);
        captchaService = mock(CaptchaService.class);
        passwordEncoder = new BCryptPasswordEncoder();
        service = new PasswordResetServiceImpl(userMapper, passwordEncoder, captchaService);

        user = new User();
        user.setId(8L);
        user.setUsername("user_1");
        user.setPassword(passwordEncoder.encode("old123"));
        user.setRole("USER");
        user.setStatus("ACTIVE");
        user.setEmail("user1@example.com");

        when(userMapper.selectOne(any())).thenReturn(user);
        when(captchaService.verify(anyString(), anyString())).thenReturn(true);
    }

    private PasswordResetCodeDTO codeRequest(String username) {
        PasswordResetCodeDTO dto = new PasswordResetCodeDTO();
        dto.setUsername(username);
        dto.setCaptchaId("cid");
        dto.setCaptchaCode("ABCD");
        return dto;
    }

    @Test
    void requestResetCode_ok() {
        PasswordResetVO vo = service.requestResetCode(codeRequest("user_1"));
        assertEquals("user_1", vo.getUsername());
        assertTrue(vo.getDemoCode().matches("\\d{6}"));
        assertEquals(600L, vo.getExpireSeconds());
        assertEquals("u***@example.com", vo.getMaskedEmail());
    }

    @Test
    void requestResetCode_wrongCaptcha() {
        when(captchaService.verify(anyString(), anyString())).thenReturn(false);
        assertThrows(BusinessException.class, () -> service.requestResetCode(codeRequest("user_1")));
    }

    @Test
    void requestResetCode_rateLimited() {
        service.requestResetCode(codeRequest("user_1"));
        BusinessException ex = assertThrows(BusinessException.class,
                () -> service.requestResetCode(codeRequest("user_1")));
        assertTrue(ex.getMessage().contains("频繁"));
    }

    @Test
    void requestResetCode_guestRejected() {
        user.setRole("GUEST");
        assertThrows(BusinessException.class, () -> service.requestResetCode(codeRequest("guest")));
    }

    @Test
    void resetPassword_okThenCodeInvalid() {
        String code = service.requestResetCode(codeRequest("user_1")).getDemoCode();
        PasswordResetDTO dto = new PasswordResetDTO();
        dto.setUsername("user_1");
        dto.setCode(code);
        dto.setNewPassword("new456");

        service.resetPassword(dto);
        verify(userMapper).update(any(), any());

        // 重置码一次性使用，成功后再用同一重置码应失败
        assertThrows(BusinessException.class, () -> service.resetPassword(dto));
    }

    @Test
    void resetPassword_maxAttempts() {
        String code = service.requestResetCode(codeRequest("user_1")).getDemoCode();
        PasswordResetDTO dto = new PasswordResetDTO();
        dto.setUsername("user_1");
        dto.setCode("000000");
        dto.setNewPassword("new456");

        for (int i = 0; i < 5; i++) {
            assertThrows(BusinessException.class, () -> service.resetPassword(dto));
        }
        // 连续输错 5 次后重置码作废，即使输入正确的重置码也不能重置
        dto.setCode(code);
        assertThrows(BusinessException.class, () -> service.resetPassword(dto));
        verify(userMapper, never()).update(any(), any());
    }

    @Test
    void resetPassword_noCode() {
        PasswordResetDTO dto = new PasswordResetDTO();
        dto.setUsername("user_1");
        dto.setCode("123456");
        dto.setNewPassword("new456");

        assertThrows(BusinessException.class, () -> service.resetPassword(dto));
        verify(userMapper, never()).update(any(), any());
    }
}
