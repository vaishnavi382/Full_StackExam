package com.ps13.occasion.occasion;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface OccasionPageRepository extends JpaRepository<OccasionPage, Long> {

    List<OccasionPage> findByCreatorIdOrderByUpdatedAtDesc(Long creatorId);

    Optional<OccasionPage> findBySlug(String slug);

    boolean existsBySlug(String slug);

    long countByCreatorId(Long creatorId);

    long countByCreatorIdAndPublishedTrue(Long creatorId);

    long countByCreatorIdAndPublishedFalse(Long creatorId);

    @Query("SELECT COALESCE(SUM(o.viewCount), 0) FROM OccasionPage o WHERE o.creator.id = :creatorId")
    long sumViewsByCreatorId(@Param("creatorId") Long creatorId);

    @Query("SELECT COALESCE(SUM(o.viewCount), 0) FROM OccasionPage o")
    long sumAllViews();

    long countByPublishedTrue();

    List<OccasionPage> findAllByOrderByCreatedAtDesc();
}
