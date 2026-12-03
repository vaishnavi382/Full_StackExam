package com.ps13.occasion.occasion;

import com.ps13.occasion.auth.CustomUserDetails;
import com.ps13.occasion.common.BadRequestException;
import com.ps13.occasion.common.MessageLocalizationHelper;
import com.ps13.occasion.creator.Role;
import com.ps13.occasion.publishing.PublishingService;
import com.ps13.occasion.template.Template;
import com.ps13.occasion.template.TemplateService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/occasion")
public class OccasionController {

    private final OccasionService occasionService;
    private final TemplateService templateService;
    private final PublishingService publishingService;
    private final MessageLocalizationHelper langHelper;

    public OccasionController(OccasionService occasionService,
                              TemplateService templateService,
                              PublishingService publishingService,
                              MessageLocalizationHelper langHelper) {
        this.occasionService = occasionService;
        this.templateService = templateService;
        this.publishingService = publishingService;
        this.langHelper = langHelper;
    }

    @GetMapping("/new")
    public String newWizard(Model model) {
        List<Template> templates = templateService.getAllActiveTemplates();
        OccasionWizardDto dto = new OccasionWizardDto();
        if (!templates.isEmpty()) {
            dto.setTemplateId(templates.get(0).getId());
        }
        model.addAttribute("wizardDto", dto);
        model.addAttribute("templates", templates);
        model.addAttribute("existingMedia", List.of());
        model.addAttribute("editMode", false);
        return "occasion/wizard";
    }

    @PostMapping("/create")
    public String createPage(@AuthenticationPrincipal CustomUserDetails user,
                             @Valid @ModelAttribute("wizardDto") OccasionWizardDto dto,
                             BindingResult bindingResult,
                             @RequestParam(value = "images", required = false) List<MultipartFile> images,
                             Model model,
                             RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("templates", templateService.getAllActiveTemplates());
            model.addAttribute("existingMedia", List.of());
            model.addAttribute("editMode", false);
            return "occasion/wizard";
        }
        try {
            OccasionPage created = occasionService.createPage(user.getId(), dto, images);
            redirectAttributes.addFlashAttribute("successMessage",
                    created.isPublished()
                            ? "Occasion page created and published!"
                            : "Occasion page saved as draft!");
            if (created.isPublished()) {
                redirectAttributes.addFlashAttribute("justPublishedId", created.getId());
            }
            return "redirect:/dashboard";
        } catch (BadRequestException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("templates", templateService.getAllActiveTemplates());
            model.addAttribute("existingMedia", List.of());
            model.addAttribute("editMode", false);
            return "occasion/wizard";
        }
    }

    @GetMapping("/edit/{id}")
    public String editWizard(@PathVariable Long id,
                             @AuthenticationPrincipal CustomUserDetails user,
                             Model model) {
        boolean isAdmin = user.getRole() == Role.ADMIN;
        OccasionPage page = occasionService.getAuthorizedPage(id, user.getId(), isAdmin);
        OccasionWizardDto dto = OccasionWizardDto.fromEntity(page);

        model.addAttribute("wizardDto", dto);
        model.addAttribute("templates", templateService.getAllActiveTemplates());
        model.addAttribute("existingMedia", page.getMediaList());
        model.addAttribute("editMode", true);
        return "occasion/wizard";
    }

    @PostMapping("/update/{id}")
    public String updatePage(@PathVariable Long id,
                             @AuthenticationPrincipal CustomUserDetails user,
                             @Valid @ModelAttribute("wizardDto") OccasionWizardDto dto,
                             BindingResult bindingResult,
                             @RequestParam(value = "images", required = false) List<MultipartFile> images,
                             Model model,
                             RedirectAttributes redirectAttributes) {
        boolean isAdmin = user.getRole() == Role.ADMIN;
        if (bindingResult.hasErrors()) {
            OccasionPage existing = occasionService.getAuthorizedPage(id, user.getId(), isAdmin);
            model.addAttribute("templates", templateService.getAllActiveTemplates());
            model.addAttribute("existingMedia", existing.getMediaList());
            model.addAttribute("editMode", true);
            return "occasion/wizard";
        }
        try {
            OccasionPage updated = occasionService.updatePage(id, user.getId(), isAdmin, dto, images);
            redirectAttributes.addFlashAttribute("successMessage", "Occasion page updated successfully!");
            if (updated.isPublished()) {
                redirectAttributes.addFlashAttribute("justPublishedId", updated.getId());
            }
            return "redirect:/dashboard";
        } catch (BadRequestException ex) {
            OccasionPage existing = occasionService.getAuthorizedPage(id, user.getId(), isAdmin);
            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("templates", templateService.getAllActiveTemplates());
            model.addAttribute("existingMedia", existing.getMediaList());
            model.addAttribute("editMode", true);
            return "occasion/wizard";
        }
    }

    @GetMapping("/preview/{id}")
    public String previewPage(@PathVariable Long id,
                              @AuthenticationPrincipal CustomUserDetails user,
                              Model model) {
        boolean isAdmin = user.getRole() == Role.ADMIN;
        OccasionPage page = occasionService.getAuthorizedPage(id, user.getId(), isAdmin);
        model.addAttribute("page", page);
        model.addAttribute("labels", langHelper.getLabels(page.getLanguage(), page.getOccasionType()));
        model.addAttribute("isPreview", true);
        model.addAttribute("publicUrl", publishingService.buildPublicUrl(page.getSlug()));
        return "public/occasion-page";
    }

    @PostMapping("/duplicate/{id}")
    public String duplicatePage(@PathVariable Long id,
                                @AuthenticationPrincipal CustomUserDetails user,
                                RedirectAttributes redirectAttributes) {
        boolean isAdmin = user.getRole() == Role.ADMIN;
        occasionService.duplicatePage(id, user.getId(), isAdmin);
        redirectAttributes.addFlashAttribute("successMessage", "Occasion page duplicated as a new draft.");
        return "redirect:/dashboard";
    }

    @PostMapping("/delete/{id}")
    public String deletePage(@PathVariable Long id,
                             @AuthenticationPrincipal CustomUserDetails user,
                             RedirectAttributes redirectAttributes) {
        boolean isAdmin = user.getRole() == Role.ADMIN;
        occasionService.deletePage(id, user.getId(), isAdmin);
        redirectAttributes.addFlashAttribute("successMessage", "Occasion page deleted.");
        return "redirect:/dashboard";
    }
}
