package com.ps13.occasion.config;

import com.ps13.occasion.creator.Creator;
import com.ps13.occasion.creator.CreatorRepository;
import com.ps13.occasion.creator.Role;
import com.ps13.occasion.template.Template;
import com.ps13.occasion.template.TemplateRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class DataInitializer implements CommandLineRunner {

    private final TemplateRepository templateRepository;
    private final CreatorRepository creatorRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(TemplateRepository templateRepository,
                           CreatorRepository creatorRepository,
                           PasswordEncoder passwordEncoder) {
        this.templateRepository = templateRepository;
        this.creatorRepository = creatorRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        seedTemplates();
        seedDefaultAdmin();
    }

    private void seedTemplates() {
        createTemplateIfMissing(
                "BIRTHDAY_CELEBRATION",
                "Birthday Celebration",
                "Colorful balloons, festive confetti, and joyful birthday typography.",
                "theme-birthday-celebration",
                "#ff5e7e"
        );
        createTemplateIfMissing(
                "MINIMAL_ELEGANCE",
                "Minimal Elegance",
                "Clean editorial layout, refined serif/sans pairing, and timeless calm.",
                "theme-minimal-elegance",
                "#1e293b"
        );
        createTemplateIfMissing(
                "ROMANTIC_ANNIVERSARY",
                "Romantic Anniversary",
                "Warm rose-gold hues, floral accents, and an intimate memory gallery.",
                "theme-romantic-anniversary",
                "#be185d"
        );
    }

    private void createTemplateIfMissing(String code, String name, String description,
                                         String themeClass, String accentColor) {
        if (templateRepository.findByCode(code).isEmpty()) {
            Template template = new Template();
            template.setCode(code);
            template.setName(name);
            template.setDescription(description);
            template.setThemeClass(themeClass);
            template.setAccentColor(accentColor);
            template.setActive(true);
            templateRepository.save(template);
        }
    }

    private void seedDefaultAdmin() {
        String adminEmail = "admin@occasion.local";
        if (!creatorRepository.existsByEmailIgnoreCase(adminEmail)) {
            Creator admin = new Creator();
            admin.setFullName("System Administrator");
            admin.setEmail(adminEmail);
            admin.setPasswordHash(passwordEncoder.encode("Admin@123"));
            admin.setRole(Role.ADMIN);
            admin.setEnabled(true);
            creatorRepository.save(admin);
        }
    }
}
