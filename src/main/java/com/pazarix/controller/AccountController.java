package com.pazarix.controller;

import com.pazarix.security.AppUserDetails;
import com.pazarix.service.BusinessException;
import com.pazarix.service.UserService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * HESAP BİLGİLERİM: giriş yapmış her kullanıcı (müşteri, satıcı, admin) kendi bilgilerini günceller.
 * Kimin bilgisi güncelleneceği formdan değil, oturumdaki kullanıcıdan (me.getId()) alınır;
 * böylece kimse başkasının hesabını değiştiremez.
 */
@Controller
@PreAuthorize("isAuthenticated()")
public class AccountController {
    private final UserService userService;

    public AccountController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/account")
    public String account(@AuthenticationPrincipal AppUserDetails me, Model model) {
        model.addAttribute("user", userService.get(me.getId()));
        return "account";
    }

    @PostMapping("/account")
    public String updateProfile(@RequestParam String fullName,
                                @RequestParam(required = false) String phone,
                                @AuthenticationPrincipal AppUserDetails me, RedirectAttributes ra) {
        try {
            userService.updateProfile(me.getId(), fullName, phone);
            ra.addFlashAttribute("success", "Hesap bilgileriniz güncellendi");
        } catch (BusinessException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/account";
    }

    @PostMapping("/account/password")
    public String changePassword(@RequestParam String currentPassword,
                                 @RequestParam String newPassword,
                                 @RequestParam String newPasswordConfirm,
                                 @AuthenticationPrincipal AppUserDetails me, RedirectAttributes ra) {
        try {
            userService.changePassword(me.getId(), currentPassword, newPassword, newPasswordConfirm);
            ra.addFlashAttribute("success", "Şifreniz değiştirildi");
        } catch (BusinessException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/account";
    }
}
