package com.ps13.occasion.admin;

import com.ps13.occasion.auth.CustomUserDetails;
import com.ps13.occasion.occasion.OccasionService;
import com.ps13.occasion.publishing.PublishingService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final AdminService adminService;
    private final PublishingService publishingService;
    private final OccasionService occasionService;

    public AdminController(AdminService adminService,
                           PublishingService publishingService,
                           OccasionService occasionService) {
        this.adminService = adminService;
        this.publishingService = publishingService;
        this.occasionService = occasionService;
    }

    @GetMapping
    public String adminDashboard(Model model) {
        model.addAttribute("stats", adminService.getAdminStats());
        model.addAttribute("users", adminService.getAllUsers());
        model.addAttribute("pages", adminService.getAllPages());
        return "admin/dashboard";
    }

    @PostMapping("/users/{id}/toggle-status")
    public String toggleUserStatus(@PathVariable Long id,
                                   @AuthenticationPrincipal CustomUserDetails admin,
                                   RedirectAttributes redirectAttributes) {
        adminService.toggleUserStatus(id, admin.getId());
        redirectAttributes.addFlashAttribute("successMessage", "User status updated.");
        return "redirect:/admin";
    }

    @PostMapping("/users/{id}/toggle-role")
    public String toggleUserRole(@PathVariable Long id,
                                 @AuthenticationPrincipal CustomUserDetails admin,
                                 RedirectAttributes redirectAttributes) {
        adminService.toggleUserRole(id, admin.getId());
        redirectAttributes.addFlashAttribute("successMessage", "User role updated.");
        return "redirect:/admin";
    }

    @PostMapping("/pages/{id}/unpublish")
    public String unpublishAnyPage(@PathVariable Long id,
                                   @AuthenticationPrincipal CustomUserDetails admin,
                                   RedirectAttributes redirectAttributes) {
        publishingService.unpublish(id, admin.getId(), true);
        redirectAttributes.addFlashAttribute("successMessage", "Page unpublished by admin.");
        return "redirect:/admin";
    }

    @PostMapping("/pages/{id}/publish")
    public String publishAnyPage(@PathVariable Long id,
                                 @AuthenticationPrincipal CustomUserDetails admin,
                                 RedirectAttributes redirectAttributes) {
        publishingService.publish(id, admin.getId(), true);
        redirectAttributes.addFlashAttribute("successMessage", "Page published by admin.");
        return "redirect:/admin";
    }

    @PostMapping("/pages/{id}/delete")
    public String deleteAnyPage(@PathVariable Long id,
                                @AuthenticationPrincipal CustomUserDetails admin,
                                RedirectAttributes redirectAttributes) {
        occasionService.deletePage(id, admin.getId(), true);
        redirectAttributes.addFlashAttribute("successMessage", "Page deleted by admin.");
        return "redirect:/admin";
    }
}
