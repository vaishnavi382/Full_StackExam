package com.ps13.occasion.media;

public class MediaUploadResponseDto {
    private Long id;
    private String originalFileName;
    private String publicUrl;
    private long fileSize;

    public static MediaUploadResponseDto fromEntity(Media media) {
        MediaUploadResponseDto dto = new MediaUploadResponseDto();
        dto.setId(media.getId());
        dto.setOriginalFileName(media.getOriginalFileName());
        dto.setPublicUrl(media.getPublicUrl());
        dto.setFileSize(media.getFileSize());
        return dto;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getOriginalFileName() {
        return originalFileName;
    }

    public void setOriginalFileName(String originalFileName) {
        this.originalFileName = originalFileName;
    }

    public String getPublicUrl() {
        return publicUrl;
    }

    public void setPublicUrl(String publicUrl) {
        this.publicUrl = publicUrl;
    }

    public long getFileSize() {
        return fileSize;
    }

    public void setFileSize(long fileSize) {
        this.fileSize = fileSize;
    }
}
