package com.pramaanhire.pramaanhire.service;

import com.pramaanhire.pramaanhire.dto.HrApplicationSummaryDto;
import com.pramaanhire.pramaanhire.entity.Job;
import com.pramaanhire.pramaanhire.repository.ApplicationRepository;
import com.pramaanhire.pramaanhire.repository.JobRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class HrActionService {

    private final JobRepository jobRepository;
    private final ApplicationRepository applicationRepository;

    @Transactional(readOnly = true)
    public Page<HrApplicationSummaryDto> getApplicationsForJob(Long jobId, Long hrId, Pageable pageable) {
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new RuntimeException("Job not found"));

        if (!job.getHr().getId().equals(hrId)) {
            throw new AccessDeniedException("You are not authorized to view applications for this job");
        }

        return applicationRepository.findByJobId(jobId, pageable)
                .map(app -> HrApplicationSummaryDto.builder()
                        .applicationId(app.getId())
                        .candidateName(app.getCandidate().getFullName())
                        .candidateEmail(app.getCandidate().getEmail())
                        .submittedAt(app.getSubmittedAt())
                        .status(app.getStatus())
                        .aiScore(app.getAiScore())
                        .aiSummary(app.getAiSummary())
                        .build());
    }
}
