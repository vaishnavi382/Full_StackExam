package com.ps13.occasion.common;

import com.ps13.occasion.template.TemplateService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    private final TemplateService templateService;

    public HomeController(TemplateService templateService) {
        this.templateService = templateService;
    }

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("templates", templateService.getAllActiveTemplates());
        return "index";
    }
}
