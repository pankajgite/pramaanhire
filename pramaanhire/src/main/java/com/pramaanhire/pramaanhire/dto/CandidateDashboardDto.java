package com.pramaanhire.pramaanhire.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CandidateDashboardDto {
    private long totalApplications;
    private Map<String, Long> statusBreakdown;
    private List<ApplicationSummaryDto> recentApplications;
}
