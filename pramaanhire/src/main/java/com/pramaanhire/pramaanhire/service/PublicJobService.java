package com.pramaanhire.pramaanhire.service;

import com.pramaanhire.pramaanhire.dto.JobDetailDto;
import com.pramaanhire.pramaanhire.dto.JobQuestionDto;
import com.pramaanhire.pramaanhire.dto.JobSummaryDto;
import com.pramaanhire.pramaanhire.entity.Job;
import com.pramaanhire.pramaanhire.entity.JobQuestion;
import com.pramaanhire.pramaanhire.enums.JobStatus;
import com.pramaanhire.pramaanhire.repository.JobRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PublicJobService {

    private final JobRepository jobRepository;

    @Transactional(readOnly = true)
    public Page<JobSummaryDto> getOpenJobs(Pageable pageable) {
        return jobRepository.findOpenJobs(JobStatus.OPEN, LocalDateTime.now(), pageable)
                .map(job -> JobSummaryDto.builder()
                        .id(job.getId())
                        .title(job.getTitle())
                        .location(job.getLocation())
                        .employmentType(job.getEmploymentType())
                        .status(job.getStatus())
                        .applicationDeadline(job.getApplicationDeadline())
                        .createdAt(job.getCreatedAt())
                        .questionCount(job.getQuestions().size())
                        .build());
    }

    @Transactional(readOnly = true)
    public JobDetailDto getPublicJobDetails(Long jobId) {
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new RuntimeException("Job not found"));

        // Validation: Job must be OPEN, Active, and not expired
        if (job.getStatus() != JobStatus.OPEN || !job.isActive()) {
            throw new RuntimeException("This job is no longer accepting applications");
        }
        if (job.getApplicationDeadline() != null && job.getApplicationDeadline().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("The application deadline for this job has passed");
        }

        return JobDetailDto.builder()
                .id(job.getId())
                .title(job.getTitle())
                .description(job.getDescription())
                .location(job.getLocation())
                .employmentType(job.getEmploymentType())
                .status(job.getStatus())
                .applicationDeadline(job.getApplicationDeadline())
                .createdAt(job.getCreatedAt())
                // Questions are intentionally omitted for public view
                .questions(null)
                .build();
    }
}
