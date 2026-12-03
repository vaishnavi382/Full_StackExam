package com.ps13.occasion.dashboard;

import com.ps13.occasion.occasion.OccasionPageRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DashboardService {

    private final OccasionPageRepository occasionPageRepository;

    public DashboardService(OccasionPageRepository occasionPageRepository) {
        this.occasionPageRepository = occasionPageRepository;
    }

    @Transactional(readOnly = true)
    public DashboardStatsDto getCreatorStats(Long creatorId) {
        long total = occasionPageRepository.countByCreatorId(creatorId);
        long published = occasionPageRepository.countByCreatorIdAndPublishedTrue(creatorId);
        long draft = occasionPageRepository.countByCreatorIdAndPublishedFalse(creatorId);
        long views = occasionPageRepository.sumViewsByCreatorId(creatorId);
        return new DashboardStatsDto(total, published, draft, views);
    }
}
