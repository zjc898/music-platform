package com.music.platform.service;

import com.music.platform.vo.CaptchaVO;

public interface CaptchaService {

    CaptchaVO generate();

    boolean verify(String captchaId, String captchaCode);
}
