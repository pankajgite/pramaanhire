package com.pramaanhire.pramaanhire.service;

import com.pramaanhire.pramaanhire.dto.HrApplicationDetailDto;
import com.pramaanhire.pramaanhire.dto.HrApplicationSummaryDto;
import com.pramaanhire.pramaanhire.entity.Application;
import com.pramaanhire.pramaanhire.entity.Job;
import com.pramaanhire.pramaanhire.repository.ApplicationRepository;
import com.pramaanhire.pramaanhire.repository.JobRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class HrActionService {

    private final JobRepository jobRepository;
    private final ApplicationRepository applicationRepository;

    @Value("${file.base-url}")
    private String fileBaseUrl;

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

    @Transactional(readOnly = true)
    public HrApplicationDetailDto getApplicationDetails(Long applicationId, Long hrId) {
        Application application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new RuntimeException("Application not found"));

        // Security Check: HR must own the job
        if (!application.getJob().getHr().getId().equals(hrId)) {
            throw new AccessDeniedException("You are not authorized to view this application");
        }

        HrApplicationDetailDto.AiEvaluationDto aiEvalDto = null;
        if (application.getAiEvaluation() != null) {
            aiEvalDto = HrApplicationDetailDto.AiEvaluationDto.builder()
                    .strengths(application.getAiEvaluation().getStrengths())
                    .weaknesses(application.getAiEvaluation().getWeaknesses())
                    .improvementTips(application.getAiEvaluation().getImprovementTips())
                    .confidenceScore(application.getAiEvaluation().getConfidenceScore())
                    .modelUsed(application.getAiEvaluation().getModelUsed())
                    .build();
        }

        return HrApplicationDetailDto.builder()
                .applicationId(application.getId())
                .jobId(application.getJob().getId())
                .jobTitle(application.getJob().getTitle())
                .candidateId(application.getCandidate().getId())
                .candidateName(application.getCandidate().getFullName())
                .candidateEmail(application.getCandidate().getEmail())
                .resumeUrl(fileBaseUrl + application.getResumeUrl())
                .status(application.getStatus())
                .submittedAt(application.getSubmittedAt())
                .hrNotes(application.getHrNotes())
                .aiScore(application.getAiScore())
                .aiSummary(application.getAiSummary())
                .aiEvaluation(aiEvalDto)
                .answers(application.getAnswers().stream()
                        .map(ans -> HrApplicationDetailDto.AnswerDetailDto.builder()
                                .questionText(ans.getQuestion().getQuestionText())
                                .answerText(ans.getAnswerText())
                                .build())
                        .collect(Collectors.toList()))
                .build();
    }
}
