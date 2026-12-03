package com.ps13.occasion.viewtracking;

import org.springframework.data.jpa.repository.JpaRepository;

public interface PageViewRepository extends JpaRepository<PageView, Long> {
    long countByOccasionPageId(Long occasionPageId);
}
