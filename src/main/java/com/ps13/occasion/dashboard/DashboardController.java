package com.ps13.occasion.dashboard;

import com.ps13.occasion.auth.CustomUserDetails;
import com.ps13.occasion.occasion.OccasionService;
import com.ps13.occasion.occasion.OccasionSummaryDto;
import com.ps13.occasion.publishing.PublishingService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@Controller
@RequestMapping("/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;
    private final OccasionService occasionService;
    private final PublishingService publishingService;

    public DashboardController(DashboardService dashboardService,
                               OccasionService occasionService,
                               PublishingService publishingService) {
        this.dashboardService = dashboardService;
        this.occasionService = occasionService;
        this.publishingService = publishingService;
    }

    @GetMapping
    public String dashboard(@AuthenticationPrincipal CustomUserDetails user, Model model) {
        DashboardStatsDto stats = dashboardService.getCreatorStats(user.getId());
        List<OccasionSummaryDto> pages = occasionService.getPagesForCreator(user.getId());

        model.addAttribute("stats", stats);
        model.addAttribute("pages", pages);
        model.addAttribute("creatorName", user.getFullName());
        model.addAttribute("basePublicUrl", publishingService.buildPublicUrl(""));
        return "dashboard/index";
    }
}
