package com.attendwise.controller;

import com.attendwise.dto.CommonDtos.ApiResponse;
import com.attendwise.dto.CommonDtos.PageResponse;
import com.attendwise.entity.Role;
import com.attendwise.entity.User;
import com.attendwise.exception.ResourceNotFoundException;
import com.attendwise.repository.UserRepository;
import com.attendwise.service.AuditLogService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserRepository userRepository;
    private final AuditLogService auditLogService;

    @Data
    public static class UserSummary {
        private Long id;
        private String username;
        private String email;
        private Role role;
        private boolean enabled;

        static UserSummary from(User u) {
            UserSummary s = new UserSummary();
            s.id = u.getId();
            s.username = u.getUsername();
            s.email = u.getEmail();
            s.role = u.getRole();
            s.enabled = u.isEnabled();
            return s;
        }
    }

    @GetMapping
    public ResponseEntity<PageResponse<UserSummary>> list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String direction) {

        Sort sort = direction.equalsIgnoreCase("desc") ? Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<UserSummary> result = userRepository.findAll(pageable).map(UserSummary::from);
        return ResponseEntity.ok(PageResponse.from(result));
    }

    @PutMapping("/{id}/role")
    public ResponseEntity<ApiResponse> changeRole(@PathVariable Long id, @RequestParam Role role) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
        user.setRole(role);
        userRepository.save(user);
        auditLogService.log("UPDATE_ROLE", "User", id, "Role changed to " + role);
        return ResponseEntity.ok(ApiResponse.of(true, "Role updated to " + role));
    }

    @PutMapping("/{id}/toggle-status")
    public ResponseEntity<ApiResponse> toggleStatus(@PathVariable Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
        user.setEnabled(!user.isEnabled());
        userRepository.save(user);
        auditLogService.log("TOGGLE_STATUS", "User", id, "Account enabled=" + user.isEnabled());
        return ResponseEntity.ok(ApiResponse.of(true, "User account is now " + (user.isEnabled() ? "enabled" : "disabled")));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse> delete(@PathVariable Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
        userRepository.delete(user);
        auditLogService.log("DELETE", "User", id, "User deleted: " + user.getUsername());
        return ResponseEntity.ok(ApiResponse.of(true, "User deleted successfully"));
    }
}
