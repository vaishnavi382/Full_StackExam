package com.ps13.occasion.media;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface MediaRepository extends JpaRepository<Media, Long> {
    List<Media> findByOccasionPageIdOrderByDisplayOrderAscIdAsc(Long occasionPageId);
}
