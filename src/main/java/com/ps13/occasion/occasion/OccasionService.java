package com.ps13.occasion.occasion;

import com.ps13.occasion.common.ResourceNotFoundException;
import com.ps13.occasion.common.SlugGenerator;
import com.ps13.occasion.common.UnauthorizedAccessException;
import com.ps13.occasion.creator.Creator;
import com.ps13.occasion.creator.CreatorService;
import com.ps13.occasion.media.MediaService;
import com.ps13.occasion.template.Template;
import com.ps13.occasion.template.TemplateService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class OccasionService {

    private final OccasionPageRepository occasionPageRepository;
    private final CreatorService creatorService;
    private final TemplateService templateService;
    private final MediaService mediaService;

    public OccasionService(OccasionPageRepository occasionPageRepository,
                           CreatorService creatorService,
                           TemplateService templateService,
                           MediaService mediaService) {
        this.occasionPageRepository = occasionPageRepository;
        this.creatorService = creatorService;
        this.templateService = templateService;
        this.mediaService = mediaService;
    }

    @Transactional
    public OccasionPage createPage(Long creatorId, OccasionWizardDto dto, List<MultipartFile> images) {
        Creator creator = creatorService.getById(creatorId);
        Template template = templateService.getById(dto.getTemplateId());

        OccasionPage page = new OccasionPage();
        page.setCreator(creator);
        page.setTemplate(template);
        page.setOccasionType(dto.getOccasionType());
        page.setRecipientName(dto.getRecipientName().trim());
        page.setSenderName(dto.getSenderName().trim());
        page.setTitle(dto.getTitle().trim());
        page.setPersonalMessage(dto.getPersonalMessage().trim());
        page.setLanguage(dto.getLanguage());
        page.setSlug(generateUniqueSlug(dto.getRecipientName(), dto.getOccasionType()));
        page.setPublished(dto.isPublishNow());
        if (dto.isPublishNow()) {
            page.setPublishedAt(LocalDateTime.now());
        }

        OccasionPage saved = occasionPageRepository.save(page);
        mediaService.saveImagesForPage(saved, images);
        return saved;
    }

    @Transactional
    public OccasionPage updatePage(Long pageId, Long creatorId, boolean isAdmin,
                                   OccasionWizardDto dto, List<MultipartFile> newImages) {
        OccasionPage page = getAuthorizedPage(pageId, creatorId, isAdmin);
        Template template = templateService.getById(dto.getTemplateId());

        page.setTemplate(template);
        page.setOccasionType(dto.getOccasionType());
        page.setRecipientName(dto.getRecipientName().trim());
        page.setSenderName(dto.getSenderName().trim());
        page.setTitle(dto.getTitle().trim());
        page.setPersonalMessage(dto.getPersonalMessage().trim());
        page.setLanguage(dto.getLanguage());

        if (dto.isPublishNow() && !page.isPublished()) {
            page.setPublished(true);
            page.setPublishedAt(LocalDateTime.now());
        } else if (!dto.isPublishNow() && page.isPublished()) {
            page.setPublished(false);
        }

        OccasionPage saved = occasionPageRepository.save(page);
        mediaService.saveImagesForPage(saved, newImages);
        return saved;
    }

    @Transactional(readOnly = true)
    public OccasionPage getAuthorizedPage(Long pageId, Long creatorId, boolean isAdmin) {
        OccasionPage page = occasionPageRepository.findById(pageId)
                .orElseThrow(() -> new ResourceNotFoundException("Occasion page not found."));
        if (!isAdmin && !page.getCreator().getId().equals(creatorId)) {
            throw new UnauthorizedAccessException("You do not have permission to access this occasion page.");
        }
        // Initialize mediaList within transaction
        page.getMediaList().size();
        return page;
    }

    @Transactional
    public OccasionPage duplicatePage(Long pageId, Long creatorId, boolean isAdmin) {
        OccasionPage source = getAuthorizedPage(pageId, creatorId, isAdmin);

        OccasionPage copy = new OccasionPage();
        copy.setCreator(source.getCreator());
        copy.setTemplate(source.getTemplate());
        copy.setOccasionType(source.getOccasionType());
        copy.setRecipientName(source.getRecipientName());
        copy.setSenderName(source.getSenderName());
        copy.setTitle(source.getTitle() + " (Copy)");
        copy.setPersonalMessage(source.getPersonalMessage());
        copy.setLanguage(source.getLanguage());
        copy.setSlug(generateUniqueSlug(source.getRecipientName(), source.getOccasionType()));
        copy.setPublished(false);
        copy.setViewCount(0L);

        OccasionPage savedCopy = occasionPageRepository.save(copy);
        mediaService.cloneMediaForDuplicate(source, savedCopy);
        return savedCopy;
    }

    @Transactional
    public void deletePage(Long pageId, Long creatorId, boolean isAdmin) {
        OccasionPage page = getAuthorizedPage(pageId, creatorId, isAdmin);
        mediaService.deletePhysicalFilesForPage(page);
        occasionPageRepository.delete(page);
    }

    @Transactional(readOnly = true)
    public List<OccasionSummaryDto> getPagesForCreator(Long creatorId) {
        return occasionPageRepository.findByCreatorIdOrderByUpdatedAtDesc(creatorId)
                .stream()
                .map(OccasionSummaryDto::fromEntity)
                .toList();
    }

    private String generateUniqueSlug(String recipientName, OccasionType type) {
        String candidate = SlugGenerator.generateSlug(recipientName, type);
        while (occasionPageRepository.existsBySlug(candidate)) {
            candidate = SlugGenerator.generateSlug(recipientName, type);
        }
        return candidate;
    }
}
