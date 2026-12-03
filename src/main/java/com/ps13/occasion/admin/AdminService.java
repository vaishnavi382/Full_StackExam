package com.ps13.occasion.admin;

import com.ps13.occasion.common.BadRequestException;
import com.ps13.occasion.common.ResourceNotFoundException;
import com.ps13.occasion.creator.Creator;
import com.ps13.occasion.creator.CreatorRepository;
import com.ps13.occasion.creator.Role;
import com.ps13.occasion.occasion.OccasionPageRepository;
import com.ps13.occasion.occasion.OccasionSummaryDto;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AdminService {

    private final CreatorRepository creatorRepository;
    private final OccasionPageRepository occasionPageRepository;

    public AdminService(CreatorRepository creatorRepository,
                        OccasionPageRepository occasionPageRepository) {
        this.creatorRepository = creatorRepository;
        this.occasionPageRepository = occasionPageRepository;
    }

    @Transactional(readOnly = true)
    public AdminStatsDto getAdminStats() {
        long users = creatorRepository.count();
        long pages = occasionPageRepository.count();
        long published = occasionPageRepository.countByPublishedTrue();
        long views = occasionPageRepository.sumAllViews();
        return new AdminStatsDto(users, pages, published, views);
    }

    @Transactional(readOnly = true)
    public List<Creator> getAllUsers() {
        return creatorRepository.findAll(Sort.by(Sort.Direction.DESC, "createdAt"));
    }

    @Transactional(readOnly = true)
    public List<OccasionSummaryDto> getAllPages() {
        return occasionPageRepository.findAllByOrderByCreatedAtDesc()
                .stream()
                .map(OccasionSummaryDto::fromEntity)
                .toList();
    }

    @Transactional
    public void toggleUserStatus(Long targetUserId, Long currentAdminId) {
        if (targetUserId.equals(currentAdminId)) {
            throw new BadRequestException("You cannot disable your own admin account.");
        }
        Creator user = creatorRepository.findById(targetUserId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));
        user.setEnabled(!user.isEnabled());
        creatorRepository.save(user);
    }

    @Transactional
    public void toggleUserRole(Long targetUserId, Long currentAdminId) {
        if (targetUserId.equals(currentAdminId)) {
            throw new BadRequestException("You cannot change your own role.");
        }
        Creator user = creatorRepository.findById(targetUserId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));
        user.setRole(user.getRole() == Role.ADMIN ? Role.CREATOR : Role.ADMIN);
        creatorRepository.save(user);
    }
}
