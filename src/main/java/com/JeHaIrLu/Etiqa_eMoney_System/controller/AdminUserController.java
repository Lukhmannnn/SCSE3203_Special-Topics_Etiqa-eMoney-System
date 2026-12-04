package com.JeHaIrLu.Etiqa_eMoney_System.controller;

import com.JeHaIrLu.Etiqa_eMoney_System.domain.User;
import com.JeHaIrLu.Etiqa_eMoney_System.domain.UserRole;
import com.JeHaIrLu.Etiqa_eMoney_System.domain.UserStatus;
import com.JeHaIrLu.Etiqa_eMoney_System.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** User Management, administrator side: role-based access (UC_UM_02) and account status (UC_UM_03). */
@Controller
@RequestMapping("/admin/users")
public class AdminUserController {

    private final UserService userService;

    public AdminUserController(UserService userService) {
        this.userService = userService;
    }

    // ---------- Assign role-based access control ----------

    @GetMapping("/roles")
    public String rolesPage(@RequestParam(value = "q", required = false) String q, Model model) {
        model.addAttribute("users", userService.search(q, null));
        model.addAttribute("roles", UserRole.values());
        model.addAttribute("q", q);
        model.addAttribute("totalUsers", userService.getAllUsers().size());
        model.addAttribute("customerCount", userService.countByRole(UserRole.CUSTOMER));
        model.addAttribute("staffCount", userService.countStaff());
        model.addAttribute("adminCount", userService.countByRole(UserRole.ADMINISTRATOR));
        return "officer/AdminRoles";
    }

    @PostMapping("/roles/{userId}")
    public String assignRole(@PathVariable("userId") String userId,
                             @RequestParam(value = "role", defaultValue = "") String role,
                             RedirectAttributes redirectAttributes) {
        try {
            userService.assignRole(userId, role);
            redirectAttributes.addFlashAttribute("successMsg",
                    "Role updated. It applies the next time this user logs in.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            redirectAttributes.addFlashAttribute("errorMsg", e.getMessage());
        }
        return "redirect:/admin/users/roles";
    }

    // ---------- Account status and credentials ----------

    @GetMapping("/status")
    public String statusPage(@RequestParam(value = "q", required = false) String q,
                             @RequestParam(value = "status", required = false) String status,
                             Model model) {
        model.addAttribute("users", userService.search(q, status));
        model.addAttribute("q", q);
        model.addAttribute("status", status);
        model.addAttribute("totalUsers", userService.getAllUsers().size());
        model.addAttribute("activeCount", userService.countByStatus(UserStatus.ACTIVE));
        model.addAttribute("suspendedCount", userService.countByStatus(UserStatus.SUSPENDED));
        return "officer/AdminAccountStatus";
    }

    @PostMapping("/status/{userId}/suspend")
    public String suspend(@PathVariable("userId") String userId, RedirectAttributes redirectAttributes) {
        try {
            User user = userService.suspend(userId);
            redirectAttributes.addFlashAttribute("successMsg", user.getFullName() + " has been suspended.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            redirectAttributes.addFlashAttribute("errorMsg", e.getMessage());
        }
        return "redirect:/admin/users/status";
    }

    @PostMapping("/status/{userId}/reactivate")
    public String reactivate(@PathVariable("userId") String userId, RedirectAttributes redirectAttributes) {
        try {
            User user = userService.reactivate(userId);
            redirectAttributes.addFlashAttribute("successMsg", user.getFullName() + " has been reactivated.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            redirectAttributes.addFlashAttribute("errorMsg", e.getMessage());
        }
        return "redirect:/admin/users/status";
    }

    @PostMapping("/status/{userId}/reset-password")
    public String resetPassword(@PathVariable("userId") String userId, RedirectAttributes redirectAttributes) {
        try {
            User user = userService.resetCredentials(userId);
            redirectAttributes.addFlashAttribute("successMsg",
                    "A temporary password will be sent to " + user.getEmail() + ". They must change it at next login.");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMsg", e.getMessage());
        }
        return "redirect:/admin/users/status";
    }

    @PostMapping("/status/{userId}/delete")
    public String delete(@PathVariable("userId") String userId, RedirectAttributes redirectAttributes) {
        try {
            User user = userService.delete(userId);
            redirectAttributes.addFlashAttribute("successMsg", user.getFullName() + "'s account has been deleted.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            redirectAttributes.addFlashAttribute("errorMsg", e.getMessage());
        }
        return "redirect:/admin/users/status";
    }
}
