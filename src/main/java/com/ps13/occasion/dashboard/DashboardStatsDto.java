package com.ps13.occasion.dashboard;

public class DashboardStatsDto {
    private long totalPages;
    private long publishedPages;
    private long draftPages;
    private long totalViews;

    public DashboardStatsDto(long totalPages, long publishedPages, long draftPages, long totalViews) {
        this.totalPages = totalPages;
        this.publishedPages = publishedPages;
        this.draftPages = draftPages;
        this.totalViews = totalViews;
    }

    public long getTotalPages() {
        return totalPages;
    }

    public long getPublishedPages() {
        return publishedPages;
    }

    public long getDraftPages() {
        return draftPages;
    }

    public long getTotalViews() {
        return totalViews;
    }
}
