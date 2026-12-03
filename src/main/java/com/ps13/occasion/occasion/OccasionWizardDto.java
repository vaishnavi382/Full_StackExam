package com.ps13.occasion.occasion;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class OccasionWizardDto {

    private Long id;

    @NotNull(message = "Please select an occasion type")
    private OccasionType occasionType = OccasionType.BIRTHDAY;

    @NotBlank(message = "Recipient name is required")
    @Size(max = 120, message = "Recipient name cannot exceed 120 characters")
    private String recipientName;

    @NotBlank(message = "Sender name is required")
    @Size(max = 120, message = "Sender name cannot exceed 120 characters")
    private String senderName;

    @NotBlank(message = "Page title is required")
    @Size(max = 180, message = "Title cannot exceed 180 characters")
    private String title;

    @NotBlank(message = "Personal message is required")
    @Size(max = 5000, message = "Personal message cannot exceed 5000 characters")
    private String personalMessage;

    @NotNull(message = "Please select a language")
    private LanguageCode language = LanguageCode.EN;

    @NotNull(message = "Please select a template")
    private Long templateId;

    private boolean publishNow = false;

    public static OccasionWizardDto fromEntity(OccasionPage page) {
        OccasionWizardDto dto = new OccasionWizardDto();
        dto.setId(page.getId());
        dto.setOccasionType(page.getOccasionType());
        dto.setRecipientName(page.getRecipientName());
        dto.setSenderName(page.getSenderName());
        dto.setTitle(page.getTitle());
        dto.setPersonalMessage(page.getPersonalMessage());
        dto.setLanguage(page.getLanguage());
        dto.setTemplateId(page.getTemplate().getId());
        dto.setPublishNow(page.isPublished());
        return dto;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public OccasionType getOccasionType() {
        return occasionType;
    }

    public void setOccasionType(OccasionType occasionType) {
        this.occasionType = occasionType;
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

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getPersonalMessage() {
        return personalMessage;
    }

    public void setPersonalMessage(String personalMessage) {
        this.personalMessage = personalMessage;
    }

    public LanguageCode getLanguage() {
        return language;
    }

    public void setLanguage(LanguageCode language) {
        this.language = language;
    }

    public Long getTemplateId() {
        return templateId;
    }

    public void setTemplateId(Long templateId) {
        this.templateId = templateId;
    }

    public boolean isPublishNow() {
        return publishNow;
    }

    public void setPublishNow(boolean publishNow) {
        this.publishNow = publishNow;
    }
}
