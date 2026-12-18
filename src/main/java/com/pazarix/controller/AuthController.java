package com.pazarix.controller;

import com.pazarix.dto.RegisterForm;
import com.pazarix.security.AppUserDetails;
import com.pazarix.service.BusinessException;
import com.pazarix.service.UserService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthController {
    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/login")
    public String login(@AuthenticationPrincipal AppUserDetails me) {
        return me != null ? "redirect:/" : "auth/login";
    }

    @GetMapping("/register")
    public String registerForm(@AuthenticationPrincipal AppUserDetails me, Model model) {
        if (me != null) return "redirect:/";
        model.addAttribute("form", new RegisterForm());
        return "auth/register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("form") RegisterForm form, BindingResult br, RedirectAttributes ra) {

        if (form.getPassword() != null && !form.getPassword().equals(form.getPasswordConfirm())) {
            br.rejectValue("passwordConfirm", "match", "Şifreler eşleşmiyor");
        }
        if ("SELLER".equals(form.getRole())) {
            if (form.getStoreName() == null || form.getStoreName().trim().isEmpty()) {
                br.rejectValue("storeName", "required", "Satıcı hesabı için mağaza adı zorunludur");
            } else if (userService.storeNameExists(form.getStoreName())) {
                br.rejectValue("storeName", "exists", "Bu mağaza adı kullanılıyor");
            }
        }
        if (!br.hasFieldErrors("email") && userService.emailExists(form.getEmail())) {
            br.rejectValue("email", "exists", "Bu e-posta adresi zaten kayıtlı");
        }
        if (br.hasErrors()) return "auth/register";
        try {
            userService.register(form);
        } catch (BusinessException e) {
            br.reject("register", e.getMessage());
            return "auth/register";
        }
        ra.addFlashAttribute("success", "SELLER".equals(form.getRole())
                ? "Satıcı hesabınız oluşturuldu. Mağazanız yönetici onayından sonra vitrinde görünecek."
                : "Kaydınız oluşturuldu. Şimdi giriş yapabilirsiniz.");
        ra.addFlashAttribute("registeredEmail", form.getEmail());
        return "redirect:/login";
    }
}
