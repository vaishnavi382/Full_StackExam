package com.ps13.occasion.publishing;

import com.ps13.occasion.common.MessageLocalizationHelper;
import com.ps13.occasion.occasion.OccasionPage;
import com.ps13.occasion.viewtracking.PageViewService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
public class PublicPageController {

    private final PublishingService publishingService;
    private final PageViewService pageViewService;
    private final MessageLocalizationHelper langHelper;

    public PublicPageController(PublishingService publishingService,
                                PageViewService pageViewService,
                                MessageLocalizationHelper langHelper) {
        this.publishingService = publishingService;
        this.pageViewService = pageViewService;
        this.langHelper = langHelper;
    }

    @GetMapping("/p/{slug}")
    public String viewPublishedPage(@PathVariable String slug,
                                    HttpServletRequest request,
                                    Model model) {
        OccasionPage page = publishingService.getPublishedPageBySlug(slug);
        pageViewService.recordView(page, request);

        model.addAttribute("page", page);
        model.addAttribute("labels", langHelper.getLabels(page.getLanguage(), page.getOccasionType()));
        model.addAttribute("isPreview", false);
        model.addAttribute("publicUrl", publishingService.buildPublicUrl(page.getSlug()));
        return "public/occasion-page";
    }
}
