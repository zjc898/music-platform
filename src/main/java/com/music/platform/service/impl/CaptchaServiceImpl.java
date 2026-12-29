package com.music.platform.service.impl;

import com.music.platform.service.CaptchaService;
import com.music.platform.vo.CaptchaVO;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class CaptchaServiceImpl implements CaptchaService {

    private static final String CHAR_POOL = "23456789ABCDEFGHJKLMNPQRSTUVWXYZ";
    private static final int IMAGE_WIDTH = 130;
    private static final int IMAGE_HEIGHT = 44;
    private static final SecureRandom RANDOM = new SecureRandom();

    private final Map<String, CaptchaEntry> store = new ConcurrentHashMap<>();

    @Value("${captcha.expire-minutes:5}")
    private long expireMinutes;

    @Value("${captcha.length:4}")
    private int codeLength;

    @Override
    public CaptchaVO generate() {
        cleanupExpired();
        int length = Math.max(4, Math.min(codeLength, 8));
        String code = randomCode(length);
        String captchaId = UUID.randomUUID().toString().replace("-", "");
        long expireMillis = getExpireMillis();
        store.put(captchaId, new CaptchaEntry(code, System.currentTimeMillis() + expireMillis));
        return CaptchaVO.builder()
                .captchaId(captchaId)
                .image(renderImage(code))
                .expireSeconds(expireMillis / 1000)
                .build();
    }

    @Override
    public boolean verify(String captchaId, String captchaCode) {
        if (captchaId == null || captchaId.isBlank() || captchaCode == null || captchaCode.isBlank()) {
            return false;
        }
        // 验证码只允许使用一次，无论校验成功与否都立即失效
        CaptchaEntry entry = store.remove(captchaId.trim());
        if (entry == null || entry.expireAt() < System.currentTimeMillis()) {
            return false;
        }
        return entry.code().equalsIgnoreCase(captchaCode.trim());
    }

    private long getExpireMillis() {
        return Math.max(expireMinutes, 1) * 60_000L;
    }

    private String randomCode(int length) {
        StringBuilder builder = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            builder.append(CHAR_POOL.charAt(RANDOM.nextInt(CHAR_POOL.length())));
        }
        return builder.toString();
    }

    private String renderImage(String code) {
        BufferedImage image = new BufferedImage(IMAGE_WIDTH, IMAGE_HEIGHT, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        try {
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(new Color(245, 247, 250));
            g.fillRect(0, 0, IMAGE_WIDTH, IMAGE_HEIGHT);

            // 干扰线
            for (int i = 0; i < 6; i++) {
                g.setColor(randomColor(120, 200));
                g.setStroke(new BasicStroke(1.2f + RANDOM.nextFloat(),
                        BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g.drawLine(RANDOM.nextInt(IMAGE_WIDTH), RANDOM.nextInt(IMAGE_HEIGHT),
                        RANDOM.nextInt(IMAGE_WIDTH), RANDOM.nextInt(IMAGE_HEIGHT));
            }

            // 噪点
            for (int i = 0; i < 90; i++) {
                g.setColor(randomColor(100, 210));
                g.fillOval(RANDOM.nextInt(IMAGE_WIDTH), RANDOM.nextInt(IMAGE_HEIGHT), 2, 2);
            }

            // 字符
            int step = (IMAGE_WIDTH - 16) / code.length();
            Font font = new Font(Font.SANS_SERIF, Font.BOLD, 28);
            for (int i = 0; i < code.length(); i++) {
                AffineTransform oldTransform = g.getTransform();
                double angle = (RANDOM.nextInt(41) - 20) * Math.PI / 180;
                int x = 12 + i * step + RANDOM.nextInt(4);
                int y = 31 + RANDOM.nextInt(5) - 2;
                g.rotate(angle, x + 8, y - 10);
                g.setFont(font);
                g.setColor(randomColor(30, 110));
                g.drawString(String.valueOf(code.charAt(i)), x, y);
                g.setTransform(oldTransform);
            }
        } finally {
            g.dispose();
        }

        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            ImageIO.write(image, "png", out);
            return "data:image/png;base64," + Base64.getEncoder().encodeToString(out.toByteArray());
        } catch (IOException e) {
            throw new IllegalStateException("生成验证码图片失败", e);
        }
    }

    private Color randomColor(int min, int max) {
        int range = max - min;
        return new Color(
                min + RANDOM.nextInt(range),
                min + RANDOM.nextInt(range),
                min + RANDOM.nextInt(range));
    }

    private void cleanupExpired() {
        long now = System.currentTimeMillis();
        Iterator<Map.Entry<String, CaptchaEntry>> iterator = store.entrySet().iterator();
        while (iterator.hasNext()) {
            if (iterator.next().getValue().expireAt() < now) {
                iterator.remove();
            }
        }
    }

    private record CaptchaEntry(String code, long expireAt) {
    }
}
