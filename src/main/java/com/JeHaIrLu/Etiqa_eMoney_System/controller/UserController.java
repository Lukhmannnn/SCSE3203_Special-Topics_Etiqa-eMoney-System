package com.JeHaIrLu.Etiqa_eMoney_System.controller;

import com.JeHaIrLu.Etiqa_eMoney_System.domain.User;
import com.JeHaIrLu.Etiqa_eMoney_System.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.HashMap;
import java.util.Map;

/** User Management, customer side: register, log in, profile and password (UC_UM_01). */
@Controller
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    // ---------- Register ----------

    @GetMapping("/register")
    public String registerPage() {
        return "customer/CustRegister";
    }

    @PostMapping("/register")
    public String register(
            @RequestParam(value = "fullName", defaultValue = "") String fullName,
            @RequestParam(value = "icNumber", defaultValue = "") String icNumber,
            @RequestParam(value = "phone", defaultValue = "") String phone,
            @RequestParam(value = "email", defaultValue = "") String email,
            @RequestParam(value = "password", defaultValue = "") String password,
            @RequestParam(value = "confirmPassword", defaultValue = "") String confirmPassword,
            RedirectAttributes redirectAttributes) {

        try {
            userService.register(fullName, icNumber, phone, email, password, confirmPassword);
            redirectAttributes.addFlashAttribute("successMsg",
                    "Account created. Log in to open your eMoney wallet.");
            return "redirect:/login";
        } catch (IllegalArgumentException e) {
            Map<String, String> draft = new HashMap<>();
            draft.put("fullName", fullName);
            draft.put("icNumber", icNumber);
            draft.put("phone", phone);
            draft.put("email", email);
            redirectAttributes.addFlashAttribute("draft", draft);
            redirectAttributes.addFlashAttribute("errorMsg", e.getMessage());
            return "redirect:/register";
        }
    }

    // ---------- Log in ----------

    @GetMapping("/login")
    public String loginPage() {
        return "customer/CustLogin";
    }

    @PostMapping("/login")
    public String login(@RequestParam(value = "email", defaultValue = "") String email,
                        RedirectAttributes redirectAttributes) {
        try {
            User user = userService.login(email);
            redirectAttributes.addFlashAttribute("successMsg", "Welcome back, " + user.getFullName() + ".");
            return "redirect:/profile";
        } catch (IllegalArgumentException | IllegalStateException e) {
            redirectAttributes.addFlashAttribute("errorMsg", e.getMessage());
            redirectAttributes.addFlashAttribute("draftEmail", email);
            return "redirect:/login";
        }
    }

    // ---------- Profile ----------

    @GetMapping("/profile")
    public String profile(Model model) {
        model.addAttribute("user", userService.getCurrentUser());
        return "customer/CustProfile";
    }

    @PostMapping("/profile/update")
    public String updateProfile(
            @RequestParam(value = "fullName", defaultValue = "") String fullName,
            @RequestParam(value = "email", defaultValue = "") String email,
            @RequestParam(value = "phone", defaultValue = "") String phone,
            @RequestParam(value = "address", defaultValue = "") String address,
            RedirectAttributes redirectAttributes) {
        try {
            userService.updateProfile(fullName, email, phone, address);
            redirectAttributes.addFlashAttribute("successMsg", "Your profile has been saved.");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMsg", e.getMessage());
        }
        return "redirect:/profile";
    }

    @PostMapping("/profile/password")
    public String changePassword(
            @RequestParam(value = "currentPassword", defaultValue = "") String currentPassword,
            @RequestParam(value = "newPassword", defaultValue = "") String newPassword,
            @RequestParam(value = "confirmPassword", defaultValue = "") String confirmPassword,
            RedirectAttributes redirectAttributes) {
        try {
            userService.changePassword(currentPassword, newPassword, confirmPassword);
            redirectAttributes.addFlashAttribute("successMsg", "Your password has been changed.");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMsg", e.getMessage());
        }
        return "redirect:/profile";
    }
}
