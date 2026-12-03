package com.ps13.occasion.publishing;

import com.ps13.occasion.common.ResourceNotFoundException;
import com.ps13.occasion.occasion.OccasionPage;
import com.ps13.occasion.occasion.OccasionPageRepository;
import com.ps13.occasion.occasion.OccasionService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class PublishingService {

    private final OccasionPageRepository occasionPageRepository;
    private final OccasionService occasionService;
    private final String baseUrl;

    public PublishingService(OccasionPageRepository occasionPageRepository,
                             OccasionService occasionService,
                             @Value("${app.base-url:http://localhost:8080}") String baseUrl) {
        this.occasionPageRepository = occasionPageRepository;
        this.occasionService = occasionService;
        this.baseUrl = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
    }

    @Transactional
    public PublishResultDto publish(Long pageId, Long creatorId, boolean isAdmin) {
        OccasionPage page = occasionService.getAuthorizedPage(pageId, creatorId, isAdmin);
        page.setPublished(true);
        if (page.getPublishedAt() == null) {
            page.setPublishedAt(LocalDateTime.now());
        }
        occasionPageRepository.save(page);
        return new PublishResultDto(page.getId(), true, page.getSlug(), buildPublicUrl(page.getSlug()));
    }

    @Transactional
    public PublishResultDto unpublish(Long pageId, Long creatorId, boolean isAdmin) {
        OccasionPage page = occasionService.getAuthorizedPage(pageId, creatorId, isAdmin);
        page.setPublished(false);
        occasionPageRepository.save(page);
        return new PublishResultDto(page.getId(), false, page.getSlug(), buildPublicUrl(page.getSlug()));
    }

    @Transactional(readOnly = true)
    public OccasionPage getPublishedPageBySlug(String slug) {
        OccasionPage page = occasionPageRepository.findBySlug(slug)
                .orElseThrow(() -> new ResourceNotFoundException("Occasion page not found."));
        if (!page.isPublished()) {
            throw new ResourceNotFoundException("This occasion page is not published yet or has been unpublished.");
        }
        page.getMediaList().size();
        return page;
    }

    public String buildPublicUrl(String slug) {
        return baseUrl + "/p/" + slug;
    }
}
