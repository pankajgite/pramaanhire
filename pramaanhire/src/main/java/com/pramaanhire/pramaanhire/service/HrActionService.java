package com.pramaanhire.pramaanhire.service;

import com.pramaanhire.pramaanhire.dto.AllowedActionsDto;
import com.pramaanhire.pramaanhire.dto.HrApplicationDetailDto;
import com.pramaanhire.pramaanhire.dto.HrApplicationSummaryDto;
import com.pramaanhire.pramaanhire.dto.RejectionEmailDto;
import com.pramaanhire.pramaanhire.dto.UpdateStatusRequest;
import com.pramaanhire.pramaanhire.entity.AiEvaluation;
import com.pramaanhire.pramaanhire.entity.Application;
import com.pramaanhire.pramaanhire.entity.Job;
import com.pramaanhire.pramaanhire.enums.ApplicationStatus;
import com.pramaanhire.pramaanhire.repository.ApplicationRepository;
import com.pramaanhire.pramaanhire.repository.JobRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class HrActionService {

    private final JobRepository jobRepository;
    private final ApplicationRepository applicationRepository;
    private final EmailService emailService;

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

    @Transactional
    public void updateApplicationStatus(Long applicationId, UpdateStatusRequest request, Long hrId) {
        Application application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new RuntimeException("Application not found"));

        // Security Check
        if (!application.getJob().getHr().getId().equals(hrId)) {
            throw new AccessDeniedException("You are not authorized to update this application");
        }

        ApplicationStatus currentStatus = application.getStatus();
        ApplicationStatus newStatus = request.getStatus();

        // Idempotency Check: If status is same, do nothing
        if (currentStatus == newStatus) {
            // We can optionally update notes if they changed, but let's assume status update implies status change intent.
            // If only notes are being updated, we should allow it but NOT send email.
            
            if (request.getHrNotes() != null && !request.getHrNotes().trim().isEmpty()) {
                application.setHrNotes(request.getHrNotes());
                applicationRepository.save(application);
            }
            return; // Exit early, no email trigger
        }

        // Validate Transitions
        validateStatusTransition(currentStatus, newStatus);

        application.setStatus(newStatus);
        
        if (request.getHrNotes() != null && !request.getHrNotes().trim().isEmpty()) {
            application.setHrNotes(request.getHrNotes());
        }

        applicationRepository.save(application);

        // Trigger Emails based on Status Change
        String candidateEmail = application.getCandidate().getEmail();
        String candidateName = application.getCandidate().getFullName();
        String jobTitle = application.getJob().getTitle();

        if (newStatus == ApplicationStatus.SHORTLISTED) {
            emailService.sendShortlistedEmail(candidateEmail, candidateName, jobTitle);
        } else if (newStatus == ApplicationStatus.HIRED) {
            emailService.sendHiredEmail(candidateEmail, candidateName, jobTitle);
        } else if (newStatus == ApplicationStatus.REJECTED) {
            // Prepare DTO to avoid LazyInitializationException in Async thread
            AiEvaluation eval = application.getAiEvaluation();
            RejectionEmailDto emailDto = RejectionEmailDto.builder()
                    .candidateEmail(candidateEmail)
                    .candidateName(candidateName)
                    .jobTitle(jobTitle)
                    .strengths(eval != null ? eval.getStrengths() : null)
                    .weaknesses(eval != null ? eval.getWeaknesses() : null)
                    .improvementTips(eval != null ? eval.getImprovementTips() : null)
                    .build();
            
            emailService.sendRejectionEmail(emailDto);
        }
    }

    @Transactional(readOnly = true)
    public AllowedActionsDto getAllowedActions(Long applicationId, Long hrId) {
        Application application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new RuntimeException("Application not found"));

        if (!application.getJob().getHr().getId().equals(hrId)) {
            throw new AccessDeniedException("You are not authorized to view this application");
        }

        List<ApplicationStatus> allowed = new ArrayList<>();
        ApplicationStatus current = application.getStatus();

        switch (current) {
            case SUBMITTED:
                allowed.add(ApplicationStatus.UNDER_REVIEW);
                allowed.add(ApplicationStatus.REJECTED);
                break;
            case UNDER_REVIEW:
                allowed.add(ApplicationStatus.SHORTLISTED);
                allowed.add(ApplicationStatus.REJECTED);
                break;
            case SHORTLISTED:
                allowed.add(ApplicationStatus.HIRED);
                allowed.add(ApplicationStatus.REJECTED);
                break;
            default:
                // Terminal states have no next actions
                break;
        }

        return AllowedActionsDto.builder()
                .applicationId(application.getId())
                .currentStatus(current)
                .allowedTransitions(allowed)
                .build();
    }

    private void validateStatusTransition(ApplicationStatus current, ApplicationStatus next) {
        if (current == next) return; // No change is valid

        boolean isValid = false;

        switch (current) {
            case SUBMITTED:
                if (next == ApplicationStatus.UNDER_REVIEW || next == ApplicationStatus.REJECTED) isValid = true;
                break;
            case UNDER_REVIEW:
                if (next == ApplicationStatus.SHORTLISTED || next == ApplicationStatus.REJECTED) isValid = true;
                break;
            case SHORTLISTED:
                if (next == ApplicationStatus.HIRED || next == ApplicationStatus.REJECTED) isValid = true;
                break;
            case REJECTED:
            case HIRED:
            case WITHDRAWN:
                // Terminal states
                isValid = false;
                break;
            default:
                isValid = false;
        }

        if (!isValid) {
            throw new RuntimeException("Invalid status transition from " + current + " to " + next);
        }
    }
}
