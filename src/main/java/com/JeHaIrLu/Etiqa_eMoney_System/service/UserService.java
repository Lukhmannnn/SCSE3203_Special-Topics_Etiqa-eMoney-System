package com.JeHaIrLu.Etiqa_eMoney_System.service;

import com.JeHaIrLu.Etiqa_eMoney_System.domain.User;
import com.JeHaIrLu.Etiqa_eMoney_System.domain.UserRole;
import com.JeHaIrLu.Etiqa_eMoney_System.domain.UserStatus;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;

/**
 * User Management business rules and Phase 1 sample data.
 */
@Service
public class UserService {

    private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");
    private static final Pattern IC = Pattern.compile("^(\\d{6})-?(\\d{2})-?(\\d{4})$");
    private static final Pattern PHONE = Pattern.compile("^\\+?[0-9][0-9\\s-]{8,13}$");

    private final List<User> users = new ArrayList<>();
    private int nextSequence = 10;

    // Phase 1 only: the "signed-in" user is shared by every browser.
    private User currentUser;

    public UserService() {
        users.add(new User("USR-001", "Aisyah Rahman", "950101-14-5678", "aisyah@example.com", "012-345 6789",
                "12 Jalan Setia 3, Kajang, Selangor", UserRole.CUSTOMER, UserStatus.ACTIVE, 2000.00, false,
                LocalDate.of(2026, 3, 12)));
        users.add(new User("USR-002", "Kumar Selvam", "900515-10-1234", "kumar.s@example.com", "013-778 2201",
                "8 Lorong Maju, Petaling Jaya, Selangor", UserRole.CUSTOMER, UserStatus.SUSPENDED, 0.00, false,
                LocalDate.of(2026, 4, 2)));
        users.add(new User("USR-003", "Mei Ling Chong", "881122-08-4410", "meiling@example.com", "016-220 9988",
                "55 Jalan Bukit, Johor Bahru, Johor", UserRole.CUSTOMER, UserStatus.ACTIVE, 420.00, true,
                LocalDate.of(2026, 5, 20)));
        users.add(new User("USR-004", "Hafiz Daud", "870303-14-1122", "hafiz.daud@etiqa.com", "019-882 1010",
                "", UserRole.CLAIMS_OFFICER, UserStatus.ACTIVE, 0.00, false, LocalDate.of(2025, 11, 3)));
        users.add(new User("USR-005", "Farah Ismail", "910820-10-5566", "farah.ismail@etiqa.com", "017-334 7788",
                "", UserRole.FINANCE_OFFICER, UserStatus.ACTIVE, 0.00, false, LocalDate.of(2025, 11, 3)));
        users.add(new User("USR-006", "Daniel Tan", "890707-07-9090", "daniel.tan@etiqa.com", "012-901 4455",
                "", UserRole.RISK_OFFICER, UserStatus.ACTIVE, 0.00, false, LocalDate.of(2025, 12, 1)));
        users.add(new User("USR-007", "Irfan Syahmi", "960214-14-3030", "irfan.syahmi@etiqa.com", "011-2345 6677",
                "", UserRole.ADMINISTRATOR, UserStatus.ACTIVE, 0.00, false, LocalDate.of(2025, 10, 15)));
        users.add(new User("USR-008", "Dato' Rahim", "720901-14-2020", "rahim@etiqa.com", "012-777 1212",
                "", UserRole.CUSTOMER, UserStatus.ACTIVE, 0.00, false, LocalDate.of(2025, 10, 15)));
        users.add(new User("USR-009", "Siti Nurhaliza", "930630-12-7788", "siti.n@example.com", "014-556 3300",
                "21 Jalan Damai, Shah Alam, Selangor", UserRole.CUSTOMER, UserStatus.ACTIVE, 0.00, false,
                LocalDate.of(2026, 6, 8)));
        currentUser = users.get(0);
    }

    // ---------- Queries ----------

    public List<User> getAllUsers() {
        return users;
    }

    public List<User> search(String keyword, String status) {
        String q = keyword == null ? "" : keyword.trim().toLowerCase();
        return users.stream()
                .filter(u -> q.isEmpty()
                        || u.getFullName().toLowerCase().contains(q)
                        || u.getEmail().toLowerCase().contains(q)
                        || u.getUserId().toLowerCase().contains(q))
                .filter(u -> status == null || status.isBlank() || u.getStatus().name().equalsIgnoreCase(status))
                .toList();
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public long countByStatus(UserStatus status) {
        return users.stream().filter(u -> u.getStatus() == status).count();
    }

    public long countByRole(UserRole role) {
        return users.stream().filter(u -> u.getRole() == role).count();
    }

    public long countStaff() {
        return users.stream().filter(u -> u.getRole() != UserRole.CUSTOMER).count();
    }

    // ---------- Customer: register, log in, profile ----------

    public User register(String fullName, String icNumber, String phone, String email,
                         String password, String confirmPassword) {
        fullName = clean(fullName);
        email = clean(email);
        phone = clean(phone);
        if (fullName.isEmpty()) throw new IllegalArgumentException("Please enter your full name.");
        String ic = normaliseIc(icNumber);
        validateEmail(email);
        validatePhone(phone);
        validateNewPassword(password, confirmPassword);
        if (findByEmail(email).isPresent()) {
            throw new IllegalArgumentException("That email address is already registered.");
        }
        final String icFinal = ic;
        if (users.stream().anyMatch(u -> u.getIcNumber().equals(icFinal))) {
            throw new IllegalArgumentException("That IC number is already registered.");
        }
        // The password is only checked here in Phase 1.
        User user = new User(String.format("USR-%03d", nextSequence++), fullName, ic, email, phone, "",
                UserRole.CUSTOMER, UserStatus.ACTIVE, 0.00, false, LocalDate.now());
        users.add(user);
        return user;
    }

    /** Phase 1: finds the account by email only. */
    public User login(String email) {
        User user = findByEmail(clean(email)).orElseThrow(
                () -> new IllegalArgumentException("We could not find an account with that email address."));
        if (user.isSuspended()) {
            throw new IllegalStateException("This account is suspended. Please contact Etiqa customer service.");
        }
        currentUser = user;
        return user;
    }

    public void updateProfile(String fullName, String email, String phone, String address) {
        fullName = clean(fullName);
        email = clean(email);
        phone = clean(phone);
        if (fullName.isEmpty()) throw new IllegalArgumentException("Please enter your full name.");
        validateEmail(email);
        validatePhone(phone);
        final String emailFinal = email;
        boolean taken = users.stream()
                .anyMatch(u -> u != currentUser && u.getEmail().equalsIgnoreCase(emailFinal));
        if (taken) throw new IllegalArgumentException("That email address is already used by another account.");
        currentUser.setFullName(fullName);
        currentUser.setEmail(email);
        currentUser.setPhone(phone);
        currentUser.setAddress(clean(address));
    }

    public void changePassword(String currentPassword, String newPassword, String confirmPassword) {
        if (currentPassword == null || currentPassword.isEmpty()) {
            throw new IllegalArgumentException("Please enter your current password.");
        }
        validateNewPassword(newPassword, confirmPassword);
    }

    // ---------- Administrator: roles, account status, credentials ----------

    public void assignRole(String userId, String roleName) {
        User user = getById(userId);
        UserRole role;
        try {
            role = UserRole.valueOf(roleName);
        } catch (IllegalArgumentException | NullPointerException e) {
            throw new IllegalArgumentException("Please choose a valid role.");
        }
        if (user.getRole() == role) {
            throw new IllegalArgumentException(user.getFullName() + " is already a " + role.getLabel() + ".");
        }
        if (role != UserRole.ADMINISTRATOR && isLastActiveAdministrator(user)) {
            throw new IllegalStateException("At least one active administrator is required.");
        }
        user.setRole(role);
    }

    public User suspend(String userId) {
        User user = getById(userId);
        if (user.isSuspended()) throw new IllegalStateException(user.getFullName() + " is already suspended.");
        if (isLastActiveAdministrator(user)) {
            throw new IllegalStateException("The last active administrator cannot be suspended.");
        }
        user.setStatus(UserStatus.SUSPENDED);
        return user;
    }

    public User reactivate(String userId) {
        User user = getById(userId);
        if (user.isActive()) throw new IllegalStateException(user.getFullName() + " is already active.");
        user.setStatus(UserStatus.ACTIVE);
        return user;
    }

    /** Phase 2: generates a one-time password and emails it. Phase 1 only checks the user exists. */
    public User resetCredentials(String userId) {
        return getById(userId);
    }

    public User delete(String userId) {
        User user = getById(userId);
        if (user.hasOutstandingFunds()) {
            throw new IllegalStateException(user.getFullName()
                    + " still has a wallet balance or a pending payout, so the account cannot be deleted.");
        }
        if (isLastActiveAdministrator(user)) {
            throw new IllegalStateException("The last active administrator cannot be deleted.");
        }
        users.remove(user);
        return user;
    }

    public Optional<User> findById(String userId) {
        return users.stream().filter(u -> u.getUserId().equals(userId)).findFirst();
    }

    // ---------- Helpers ----------

    private User getById(String userId) {
        return users.stream().filter(u -> u.getUserId().equals(userId)).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("User not found."));
    }

    private Optional<User> findByEmail(String email) {
        return users.stream().filter(u -> u.getEmail().equalsIgnoreCase(email)).findFirst();
    }

    private boolean isLastActiveAdministrator(User user) {
        if (user.getRole() != UserRole.ADMINISTRATOR || !user.isActive()) return false;
        return users.stream().filter(u -> u.getRole() == UserRole.ADMINISTRATOR && u.isActive()).count() == 1;
    }

    private String clean(String value) {
        return value == null ? "" : value.trim();
    }

    private String normaliseIc(String icNumber) {
        var matcher = IC.matcher(clean(icNumber));
        if (!matcher.matches()) {
            throw new IllegalArgumentException("Please enter a valid IC number, for example 950101-14-5678.");
        }
        return matcher.group(1) + "-" + matcher.group(2) + "-" + matcher.group(3);
    }

    private void validateEmail(String email) {
        if (!EMAIL.matcher(email).matches()) {
            throw new IllegalArgumentException("Please enter a valid email address.");
        }
    }

    private void validatePhone(String phone) {
        if (!PHONE.matcher(phone).matches()) {
            throw new IllegalArgumentException("Please enter a valid phone number.");
        }
    }

    private void validateNewPassword(String password, String confirmPassword) {
        if (password == null || password.length() < 8
                || password.chars().noneMatch(Character::isDigit)
                || password.chars().allMatch(Character::isLetterOrDigit)) {
            throw new IllegalArgumentException("The password needs at least 8 characters, with a number and a symbol.");
        }
        if (!password.equals(confirmPassword)) {
            throw new IllegalArgumentException("The two passwords do not match.");
        }
    }
}
