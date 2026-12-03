package com.ps13.occasion.admin;

public class AdminStatsDto {
    private long totalUsers;
    private long totalPages;
    private long publishedPages;
    private long totalViews;

    public AdminStatsDto(long totalUsers, long totalPages, long publishedPages, long totalViews) {
        this.totalUsers = totalUsers;
        this.totalPages = totalPages;
        this.publishedPages = publishedPages;
        this.totalViews = totalViews;
    }

    public long getTotalUsers() {
        return totalUsers;
    }

    public long getTotalPages() {
        return totalPages;
    }

    public long getPublishedPages() {
        return publishedPages;
    }

    public long getTotalViews() {
        return totalViews;
    }
}
