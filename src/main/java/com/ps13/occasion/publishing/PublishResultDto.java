package com.ps13.occasion.publishing;

public class PublishResultDto {
    private Long id;
    private boolean published;
    private String slug;
    private String publicUrl;

    public PublishResultDto(Long id, boolean published, String slug, String publicUrl) {
        this.id = id;
        this.published = published;
        this.slug = slug;
        this.publicUrl = publicUrl;
    }

    public Long getId() {
        return id;
    }

    public boolean isPublished() {
        return published;
    }

    public String getSlug() {
        return slug;
    }

    public String getPublicUrl() {
        return publicUrl;
    }
}
