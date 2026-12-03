package com.ps13.occasion.creator;

import com.ps13.occasion.common.ResourceNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class CreatorService {

    private final CreatorRepository creatorRepository;

    public CreatorService(CreatorRepository creatorRepository) {
        this.creatorRepository = creatorRepository;
    }

    public Creator getById(Long id) {
        return creatorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Creator not found."));
    }

    public Creator getByEmail(String email) {
        return creatorRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResourceNotFoundException("Creator not found."));
    }
}
