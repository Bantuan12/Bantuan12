package com.langleague.security;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.util.Base64;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import javax.imageio.ImageIO;
import org.springframework.stereotype.Service;

/**
 * Captcha service: generate and verify simple captcha images
 */
@Service
public class CaptchaService {

    // Cache for captchaId -> captchaText, expires in 1 minute
    private final Cache<String, String> captchaCache = Caffeine.newBuilder()
        .expireAfterWrite(1, TimeUnit.MINUTES)
        .maximumSize(1000)
        .build();

    private static final String CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";

    // Generate new captcha (id + base64 image)
    public Captcha generateCaptcha() {
        String text = generateRandomText(6);
        String id = UUID.randomUUID().toString();
        captchaCache.put(id, text);

        String image = createImageBase64(text);
        return new Captcha(id, image);
    }

    // Verify captcha value and invalidate it
    public boolean verifyCaptcha(String captchaId, String answer) {
        String real = captchaCache.getIfPresent(captchaId);
        boolean valid = real != null && real.equalsIgnoreCase(answer);
        captchaCache.invalidate(captchaId);
        return valid;
    }

    // Generate random text
    private String generateRandomText(int length) {
        Random rand = new Random();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < length; i++) {
            sb.append(CHARS.charAt(rand.nextInt(CHARS.length())));
        }
        return sb.toString();
    }

    // Create Base64 PNG image
    private String createImageBase64(String text) {
        try {
            int width = 160, height = 50;
            BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
            Graphics2D g2 = image.createGraphics();

            g2.setColor(Color.LIGHT_GRAY);
            g2.fillRect(0, 0, width, height);

            g2.setFont(new Font("Arial", Font.BOLD, 40));
            g2.setColor(Color.BLACK);
            g2.drawString(text, 20, 40);

            g2.dispose();

            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            ImageIO.write(image, "png", baos);
            return "data:image/png;base64," + Base64.getEncoder().encodeToString(baos.toByteArray());
        } catch (Exception e) {
            throw new RuntimeException("Cannot generate captcha image", e);
        }
    }

    // Simple DTO for captcha
    public record Captcha(String captchaId, String captchaImage) {}
}
