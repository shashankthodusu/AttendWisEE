package com.attendwise.controller;

import com.attendwise.dto.CommonDtos.ApiResponse;
import com.attendwise.dto.CommonDtos.PageResponse;
import com.attendwise.dto.EmployeeDtos.*;
import com.attendwise.service.EmployeeService;
import com.attendwise.service.FileStorageService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequiredArgsConstructor
public class EmployeeController {

    private final EmployeeService employeeService;
    private final FileStorageService fileStorageService;

    // ---- Admin / Manager: employee directory management ----
    @GetMapping("/api/employees")
    public ResponseEntity<PageResponse<EmployeeResponse>> search(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String department,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String direction) {

        Sort sort = direction.equalsIgnoreCase("desc") ? Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        return ResponseEntity.ok(PageResponse.from(employeeService.search(keyword, department, pageable)));
    }

    @GetMapping("/api/employees/{id}")
    public ResponseEntity<EmployeeResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(employeeService.getById(id));
    }

    @PutMapping("/api/employees/{id}")
    public ResponseEntity<EmployeeResponse> update(@PathVariable Long id, @Valid @RequestBody EmployeeRequest request) {
        return ResponseEntity.ok(employeeService.update(id, request));
    }

    @DeleteMapping("/api/employees/{id}")
    public ResponseEntity<ApiResponse> delete(@PathVariable Long id) {
        employeeService.delete(id);
        return ResponseEntity.ok(ApiResponse.of(true, "Employee deleted successfully"));
    }

    // ---- Self-service profile endpoints (any authenticated role) ----
    @GetMapping("/api/profile")
    public ResponseEntity<EmployeeResponse> myProfile(Authentication authentication) {
        return ResponseEntity.ok(employeeService.getByUsername(authentication.getName()));
    }

    @PutMapping("/api/profile")
    public ResponseEntity<EmployeeResponse> updateMyProfile(Authentication authentication,
                                                             @Valid @RequestBody EmployeeRequest request) {
        EmployeeResponse current = employeeService.getByUsername(authentication.getName());
        return ResponseEntity.ok(employeeService.update(current.getId(), request));
    }

    @PostMapping(value = "/api/profile/image", consumes = "multipart/form-data")
    public ResponseEntity<ApiResponse> uploadProfileImage(Authentication authentication,
                                                           @RequestParam("file") MultipartFile file) {
        EmployeeResponse current = employeeService.getByUsername(authentication.getName());
        String path = fileStorageService.store(file, "profile-images");
        employeeService.updateProfileImage(current.getId(), path);
        return ResponseEntity.ok(ApiResponse.of(true, "Profile image uploaded: " + path));
    }
}
