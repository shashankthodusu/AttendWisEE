package com.attendwise.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.domain.Page;

import java.util.List;

public class CommonDtos {

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PageResponse<T> {
        private List<T> content;
        private int pageNumber;
        private int pageSize;
        private long totalElements;
        private int totalPages;
        private boolean last;

        public static <T> PageResponse<T> from(Page<T> page) {
            return new PageResponse<>(
                    page.getContent(),
                    page.getNumber(),
                    page.getSize(),
                    page.getTotalElements(),
                    page.getTotalPages(),
                    page.isLast()
            );
        }
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ApiResponse {
        private boolean success;
        private String message;

        public static ApiResponse of(boolean success, String message) {
            return new ApiResponse(success, message);
        }
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DashboardStats {
        private long totalEmployees;
        private long presentToday;
        private long absentToday;
        private long onLeaveToday;
        private long pendingLeaveRequests;
        private long approvedLeaveRequests;
        private long rejectedLeaveRequests;
        private double attendancePercentageThisMonth;
    }
}
