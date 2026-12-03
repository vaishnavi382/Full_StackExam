package com.ps13.occasion.creator;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface CreatorRepository extends JpaRepository<Creator, Long> {
    Optional<Creator> findByEmailIgnoreCase(String email);
    boolean existsByEmailIgnoreCase(String email);
}
