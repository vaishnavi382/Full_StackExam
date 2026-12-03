package com.ps13.occasion.occasion;

import java.time.LocalDateTime;

public class OccasionSummaryDto {
    private Long id;
    private String title;
    private String recipientName;
    private String senderName;
    private OccasionType occasionType;
    private LanguageCode language;
    private String templateName;
    private String templateCode;
    private String slug;
    private boolean published;
    private long viewCount;
    private int mediaCount;
    private String creatorName;
    private String creatorEmail;
    private LocalDateTime updatedAt;
    private LocalDateTime publishedAt;

    public static OccasionSummaryDto fromEntity(OccasionPage page) {
        OccasionSummaryDto dto = new OccasionSummaryDto();
        dto.setId(page.getId());
        dto.setTitle(page.getTitle());
        dto.setRecipientName(page.getRecipientName());
        dto.setSenderName(page.getSenderName());
        dto.setOccasionType(page.getOccasionType());
        dto.setLanguage(page.getLanguage());
        dto.setTemplateName(page.getTemplate().getName());
        dto.setTemplateCode(page.getTemplate().getCode());
        dto.setSlug(page.getSlug());
        dto.setPublished(page.isPublished());
        dto.setViewCount(page.getViewCount());
        dto.setMediaCount(page.getMediaList() != null ? page.getMediaList().size() : 0);
        dto.setCreatorName(page.getCreator().getFullName());
        dto.setCreatorEmail(page.getCreator().getEmail());
        dto.setUpdatedAt(page.getUpdatedAt());
        dto.setPublishedAt(page.getPublishedAt());
        return dto;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getRecipientName() {
        return recipientName;
    }

    public void setRecipientName(String recipientName) {
        this.recipientName = recipientName;
    }

    public String getSenderName() {
        return senderName;
    }

    public void setSenderName(String senderName) {
        this.senderName = senderName;
    }

    public OccasionType getOccasionType() {
        return occasionType;
    }

    public void setOccasionType(OccasionType occasionType) {
        this.occasionType = occasionType;
    }

    public LanguageCode getLanguage() {
        return language;
    }

    public void setLanguage(LanguageCode language) {
        this.language = language;
    }

    public String getTemplateName() {
        return templateName;
    }

    public void setTemplateName(String templateName) {
        this.templateName = templateName;
    }

    public String getTemplateCode() {
        return templateCode;
    }

    public void setTemplateCode(String templateCode) {
        this.templateCode = templateCode;
    }

    public String getSlug() {
        return slug;
    }

    public void setSlug(String slug) {
        this.slug = slug;
    }

    public boolean isPublished() {
        return published;
    }

    public void setPublished(boolean published) {
        this.published = published;
    }

    public long getViewCount() {
        return viewCount;
    }

    public void setViewCount(long viewCount) {
        this.viewCount = viewCount;
    }

    public int getMediaCount() {
        return mediaCount;
    }

    public void setMediaCount(int mediaCount) {
        this.mediaCount = mediaCount;
    }

    public String getCreatorName() {
        return creatorName;
    }

    public void setCreatorName(String creatorName) {
        this.creatorName = creatorName;
    }

    public String getCreatorEmail() {
        return creatorEmail;
    }

    public void setCreatorEmail(String creatorEmail) {
        this.creatorEmail = creatorEmail;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public LocalDateTime getPublishedAt() {
        return publishedAt;
    }

    public void setPublishedAt(LocalDateTime publishedAt) {
        this.publishedAt = publishedAt;
    }
}
