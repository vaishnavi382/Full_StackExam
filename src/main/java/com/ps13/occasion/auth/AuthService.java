package com.ps13.occasion.auth;

import com.ps13.occasion.common.BadRequestException;
import com.ps13.occasion.creator.Creator;
import com.ps13.occasion.creator.CreatorRepository;
import com.ps13.occasion.creator.Role;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final CreatorRepository creatorRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(CreatorRepository creatorRepository, PasswordEncoder passwordEncoder) {
        this.creatorRepository = creatorRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public Creator registerCreator(RegisterDto dto) {
        if (!dto.getPassword().equals(dto.getConfirmPassword())) {
            throw new BadRequestException("Passwords do not match.");
        }
        String normalizedEmail = dto.getEmail().trim().toLowerCase();
        if (creatorRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new BadRequestException("An account with this email already exists.");
        }

        Creator creator = new Creator();
        creator.setFullName(dto.getFullName().trim());
        creator.setEmail(normalizedEmail);
        creator.setPasswordHash(passwordEncoder.encode(dto.getPassword()));
        creator.setRole(Role.CREATOR);
        creator.setEnabled(true);

        return creatorRepository.save(creator);
    }
}
