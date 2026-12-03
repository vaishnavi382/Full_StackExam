package com.ps13.occasion.publishing;

import com.ps13.occasion.auth.CustomUserDetails;
import com.ps13.occasion.creator.Role;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class PublishingController {

    private final PublishingService publishingService;

    public PublishingController(PublishingService publishingService) {
        this.publishingService = publishingService;
    }

    @PostMapping("/occasion/publish/{id}")
    public String publishForm(@PathVariable Long id,
                              @AuthenticationPrincipal CustomUserDetails user,
                              RedirectAttributes redirectAttributes) {
        boolean isAdmin = user.getRole() == Role.ADMIN;
        PublishResultDto result = publishingService.publish(id, user.getId(), isAdmin);
        redirectAttributes.addFlashAttribute("successMessage",
                "Page published! Shareable URL: " + result.getPublicUrl());
        redirectAttributes.addFlashAttribute("justPublishedId", id);
        return "redirect:/dashboard";
    }

    @PostMapping("/occasion/unpublish/{id}")
    public String unpublishForm(@PathVariable Long id,
                                @AuthenticationPrincipal CustomUserDetails user,
                                RedirectAttributes redirectAttributes) {
        boolean isAdmin = user.getRole() == Role.ADMIN;
        publishingService.unpublish(id, user.getId(), isAdmin);
        redirectAttributes.addFlashAttribute("successMessage", "Page unpublished and hidden from public access.");
        return "redirect:/dashboard";
    }

    @PostMapping("/api/pages/{id}/publish")
    @ResponseBody
    public ResponseEntity<PublishResultDto> publishApi(@PathVariable Long id,
                                                       @AuthenticationPrincipal CustomUserDetails user) {
        boolean isAdmin = user.getRole() == Role.ADMIN;
        return ResponseEntity.ok(publishingService.publish(id, user.getId(), isAdmin));
    }

    @PostMapping("/api/pages/{id}/unpublish")
    @ResponseBody
    public ResponseEntity<PublishResultDto> unpublishApi(@PathVariable Long id,
                                                         @AuthenticationPrincipal CustomUserDetails user) {
        boolean isAdmin = user.getRole() == Role.ADMIN;
        return ResponseEntity.ok(publishingService.unpublish(id, user.getId(), isAdmin));
    }
}
