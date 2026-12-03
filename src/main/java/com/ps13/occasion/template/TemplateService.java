package com.ps13.occasion.template;

import com.ps13.occasion.common.ResourceNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TemplateService {

    private final TemplateRepository templateRepository;

    public TemplateService(TemplateRepository templateRepository) {
        this.templateRepository = templateRepository;
    }

    public List<Template> getAllActiveTemplates() {
        return templateRepository.findByActiveTrueOrderByIdAsc();
    }

    public Template getById(Long id) {
        return templateRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Selected template was not found."));
    }

    public Template getByCode(String code) {
        return templateRepository.findByCode(code)
                .orElseThrow(() -> new ResourceNotFoundException("Selected template was not found."));
    }
}
