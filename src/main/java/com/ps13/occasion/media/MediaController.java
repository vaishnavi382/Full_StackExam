package com.ps13.occasion.media;

import com.ps13.occasion.auth.CustomUserDetails;
import com.ps13.occasion.creator.Role;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/media")
public class MediaController {

    private final MediaService mediaService;

    public MediaController(MediaService mediaService) {
        this.mediaService = mediaService;
    }

    @DeleteMapping("/{mediaId}")
    public ResponseEntity<Map<String, String>> deleteMedia(@PathVariable Long mediaId,
                                                           @AuthenticationPrincipal CustomUserDetails user) {
        boolean isAdmin = user.getRole() == Role.ADMIN;
        mediaService.deleteMedia(mediaId, user.getId(), isAdmin);
        return ResponseEntity.ok(Map.of("message", "Image removed successfully."));
    }
}
