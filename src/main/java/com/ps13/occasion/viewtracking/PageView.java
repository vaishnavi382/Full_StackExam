package com.ps13.occasion.viewtracking;

import com.ps13.occasion.occasion.OccasionPage;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "page_views")
public class PageView {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "occasion_page_id", nullable = false)
    private OccasionPage occasionPage;

    @Column(length = 120)
    private String viewerIpHash;

    @Column(length = 255)
    private String userAgent;

    @Column(nullable = false, updatable = false)
    private LocalDateTime viewedAt;

    @PrePersist
    protected void onCreate() {
        this.viewedAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public OccasionPage getOccasionPage() {
        return occasionPage;
    }

    public void setOccasionPage(OccasionPage occasionPage) {
        this.occasionPage = occasionPage;
    }

    public String getViewerIpHash() {
        return viewerIpHash;
    }

    public void setViewerIpHash(String viewerIpHash) {
        this.viewerIpHash = viewerIpHash;
    }

    public String getUserAgent() {
        return userAgent;
    }

    public void setUserAgent(String userAgent) {
        this.userAgent = userAgent;
    }

    public LocalDateTime getViewedAt() {
        return viewedAt;
    }
}
