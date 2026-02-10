package com.pramaanhire.pramaanhire.controller;

import com.pramaanhire.pramaanhire.dto.JobDetailDto;
import com.pramaanhire.pramaanhire.dto.JobSummaryDto;
import com.pramaanhire.pramaanhire.service.PublicJobService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/jobs")
@RequiredArgsConstructor
@Tag(name = "Public Job Discovery", description = "Endpoints for candidates to browse jobs (No Auth Required)")
public class PublicJobController {

    private final PublicJobService publicJobService;

    @GetMapping
    @Operation(summary = "List all open jobs with filters (Public)")
    public ResponseEntity<Page<JobSummaryDto>> getOpenJobs(
            @Parameter(description = "Search by job title or skills (in description)") 
            @RequestParam(required = false) String title,
            
            @Parameter(description = "Filter by location") 
            @RequestParam(required = false) String location,
            
            @Parameter(description = "Filter by date posted: '24h', '7d', '30d'") 
            @RequestParam(required = false) String datePosted,
            
            @PageableDefault(sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        
        return ResponseEntity.ok(publicJobService.getOpenJobs(title, location, datePosted, pageable));
    }

    @GetMapping("/{jobId}")
    @Operation(summary = "Get details of a specific open job (Public)")
    public ResponseEntity<JobDetailDto> getJobDetails(@PathVariable Long jobId) {
        return ResponseEntity.ok(publicJobService.getPublicJobDetails(jobId));
    }
}
