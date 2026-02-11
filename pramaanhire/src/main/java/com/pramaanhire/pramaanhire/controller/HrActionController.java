package com.pramaanhire.pramaanhire.controller;

import com.pramaanhire.pramaanhire.dto.HrApplicationDetailDto;
import com.pramaanhire.pramaanhire.dto.HrApplicationSummaryDto;
import com.pramaanhire.pramaanhire.service.HrActionService;
import com.pramaanhire.pramaanhire.util.JwtUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/hr")
@RequiredArgsConstructor
@Tag(name = "HR Application Management", description = "Endpoints for HR to review applications")
@SecurityRequirement(name = "bearerAuth")
public class HrActionController {

    private final HrActionService hrActionService;
    private final JwtUtil jwtUtil;

    @GetMapping("/jobs/{jobId}/applications")
    @PreAuthorize("hasRole('HR')")
    @Operation(summary = "Get all applications for a specific job (HR only)")
    public ResponseEntity<Page<HrApplicationSummaryDto>> getApplicationsForJob(
            @RequestHeader("Authorization") String token,
            @PathVariable Long jobId,
            @PageableDefault(sort = "aiScore", direction = Sort.Direction.DESC) Pageable pageable) {
        
        String jwt = token.substring(7);
        Long hrId = jwtUtil.extractClaim(jwt, claims -> claims.get("userId", Long.class));
        
        return ResponseEntity.ok(hrActionService.getApplicationsForJob(jobId, hrId, pageable));
    }

    @GetMapping("/applications/{applicationId}")
    @PreAuthorize("hasRole('HR')")
    @Operation(summary = "Get full details of a specific application including AI evaluation")
    public ResponseEntity<HrApplicationDetailDto> getApplicationDetails(
            @RequestHeader("Authorization") String token,
            @PathVariable Long applicationId) {
        
        String jwt = token.substring(7);
        Long hrId = jwtUtil.extractClaim(jwt, claims -> claims.get("userId", Long.class));
        
        return ResponseEntity.ok(hrActionService.getApplicationDetails(applicationId, hrId));
    }
}
