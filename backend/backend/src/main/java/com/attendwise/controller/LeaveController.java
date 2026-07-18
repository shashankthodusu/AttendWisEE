package com.attendwise.controller;

import com.attendwise.dto.CommonDtos.ApiResponse;
import com.attendwise.dto.CommonDtos.PageResponse;
import com.attendwise.dto.LeaveDtos.*;
import com.attendwise.entity.LeaveStatus;
import com.attendwise.entity.LeaveType;
import com.attendwise.service.FileStorageService;
import com.attendwise.service.LeaveService;
import com.fasterxml.jackson.databind.ObjectMapper;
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
@RequestMapping("/api/leaves")
@RequiredArgsConstructor
public class LeaveController {

    private final LeaveService leaveService;
    private final FileStorageService fileStorageService;
    private final ObjectMapper objectMapper;

    // JSON-only application (no document)
    @PostMapping
    public ResponseEntity<LeaveResponse> apply(@Valid @RequestBody LeaveApplyRequest request,
                                                 Authentication authentication) {
        return ResponseEntity.ok(leaveService.apply(request, authentication.getName(), null));
    }

    // multipart application with a supporting document (e.g. medical certificate)
    @PostMapping(value = "/with-document", consumes = "multipart/form-data")
    public ResponseEntity<LeaveResponse> applyWithDocument(@RequestPart("request") String requestJson,
                                                             @RequestPart(value = "document", required = false) MultipartFile document,
                                                             Authentication authentication) throws Exception {
        LeaveApplyRequest request = objectMapper.readValue(requestJson, LeaveApplyRequest.class);
        String path = document != null ? fileStorageService.store(document, "leave-documents") : null;
        return ResponseEntity.ok(leaveService.apply(request, authentication.getName(), path));
    }

    @PutMapping("/{id}/decision")
    public ResponseEntity<LeaveResponse> decide(@PathVariable Long id,
                                                  @Valid @RequestBody LeaveDecisionRequest request,
                                                  Authentication authentication) {
        return ResponseEntity.ok(leaveService.decide(id, request, authentication.getName()));
    }

    @PutMapping("/{id}/cancel")
    public ResponseEntity<LeaveResponse> cancel(@PathVariable Long id, Authentication authentication) {
        return ResponseEntity.ok(leaveService.cancel(id, authentication.getName()));
    }

    @GetMapping
    public ResponseEntity<PageResponse<LeaveResponse>> search(
            @RequestParam(required = false) Long employeeId,
            @RequestParam(required = false) LeaveStatus status,
            @RequestParam(required = false) LeaveType leaveType,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "appliedOn") String sortBy,
            @RequestParam(defaultValue = "desc") String direction) {

        Sort sort = direction.equalsIgnoreCase("desc") ? Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        return ResponseEntity.ok(PageResponse.from(leaveService.search(employeeId, status, leaveType, pageable)));
    }
}
