package com.ps13.occasion.qr;

import com.ps13.occasion.auth.CustomUserDetails;
import com.ps13.occasion.creator.Role;
import com.ps13.occasion.occasion.OccasionPage;
import com.ps13.occasion.occasion.OccasionService;
import com.ps13.occasion.publishing.PublishingService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
public class QrCodeController {

    private final QrCodeService qrCodeService;
    private final OccasionService occasionService;
    private final PublishingService publishingService;

    public QrCodeController(QrCodeService qrCodeService,
                            OccasionService occasionService,
                            PublishingService publishingService) {
        this.qrCodeService = qrCodeService;
        this.occasionService = occasionService;
        this.publishingService = publishingService;
    }

    @GetMapping("/api/qr/{pageId}")
    public ResponseEntity<byte[]> getQrImage(@PathVariable Long pageId,
                                             @AuthenticationPrincipal CustomUserDetails user) {
        boolean isAdmin = user.getRole() == Role.ADMIN;
        OccasionPage page = occasionService.getAuthorizedPage(pageId, user.getId(), isAdmin);
        String targetUrl = publishingService.buildPublicUrl(page.getSlug());
        byte[] png = qrCodeService.generateQrCodePng(targetUrl, 320, 320);

        return ResponseEntity.ok()
                .contentType(MediaType.IMAGE_PNG)
                .body(png);
    }

    @GetMapping("/qr/{pageId}/download")
    public ResponseEntity<byte[]> downloadQr(@PathVariable Long pageId,
                                             @AuthenticationPrincipal CustomUserDetails user) {
        boolean isAdmin = user.getRole() == Role.ADMIN;
        OccasionPage page = occasionService.getAuthorizedPage(pageId, user.getId(), isAdmin);
        String targetUrl = publishingService.buildPublicUrl(page.getSlug());
        byte[] png = qrCodeService.generateQrCodePng(targetUrl, 512, 512);

        String filename = page.getSlug() + "-qr.png";
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .contentType(MediaType.IMAGE_PNG)
                .body(png);
    }

    @GetMapping("/api/qr/public/{slug}")
    public ResponseEntity<byte[]> getPublicQr(@PathVariable String slug) {
        OccasionPage page = publishingService.getPublishedPageBySlug(slug);
        String targetUrl = publishingService.buildPublicUrl(page.getSlug());
        byte[] png = qrCodeService.generateQrCodePng(targetUrl, 280, 280);

        return ResponseEntity.ok()
                .contentType(MediaType.IMAGE_PNG)
                .body(png);
    }

    @GetMapping("/qr/public/{slug}/download")
    public ResponseEntity<byte[]> downloadPublicQr(@PathVariable String slug) {
        OccasionPage page = publishingService.getPublishedPageBySlug(slug);
        String targetUrl = publishingService.buildPublicUrl(page.getSlug());
        byte[] png = qrCodeService.generateQrCodePng(targetUrl, 512, 512);

        String filename = page.getSlug() + "-qr.png";
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .contentType(MediaType.IMAGE_PNG)
                .body(png);
    }
}
