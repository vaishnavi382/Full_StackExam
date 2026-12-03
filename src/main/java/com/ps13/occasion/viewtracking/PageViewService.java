package com.ps13.occasion.viewtracking;

import com.ps13.occasion.occasion.OccasionPage;
import com.ps13.occasion.occasion.OccasionPageRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

@Service
public class PageViewService {

    private final PageViewRepository pageViewRepository;
    private final OccasionPageRepository occasionPageRepository;

    public PageViewService(PageViewRepository pageViewRepository,
                           OccasionPageRepository occasionPageRepository) {
        this.pageViewRepository = pageViewRepository;
        this.occasionPageRepository = occasionPageRepository;
    }

    @Transactional
    public void recordView(OccasionPage page, HttpServletRequest request) {
        PageView view = new PageView();
        view.setOccasionPage(page);
        view.setViewerIpHash(hashIp(extractClientIp(request)));

        String ua = request.getHeader("User-Agent");
        if (ua != null && ua.length() > 250) {
            ua = ua.substring(0, 250);
        }
        view.setUserAgent(ua);
        pageViewRepository.save(view);

        page.setViewCount(page.getViewCount() + 1);
        occasionPageRepository.save(page);
    }

    private String extractClientIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            return forwarded.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }

    private String hashIp(String ip) {
        if (ip == null) {
            return "unknown";
        }
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(ip.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder();
            for (int i = 0; i < 12 && i < hash.length; i++) {
                hex.append(String.format("%02x", hash[i]));
            }
            return hex.toString();
        } catch (NoSuchAlgorithmException e) {
            return "unknown";
        }
    }
}
