package com.pramaanhire.pramaanhire.service;

import com.pramaanhire.pramaanhire.dto.RejectionEmailDto;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {

    private final JavaMailSender mailSender;

    @Async
    public void sendRejectionEmail(RejectionEmailDto emailDto) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setTo(emailDto.getCandidateEmail());
            helper.setSubject("Update on your application for " + emailDto.getJobTitle());

            String htmlContent = buildRejectionEmailContent(emailDto);
            helper.setText(htmlContent, true);

            mailSender.send(message);
            log.info("Rejection email sent to {}", emailDto.getCandidateEmail());

        } catch (MessagingException e) {
            log.error("Failed to send rejection email", e);
        }
    }

    private String buildRejectionEmailContent(RejectionEmailDto dto) {
        StringBuilder sb = new StringBuilder();
        sb.append("<html><body>");
        sb.append("<h2>Application Update</h2>");
        sb.append("<p>Dear ").append(dto.getCandidateName()).append(",</p>");
        sb.append("<p>Thank you for your interest in the <strong>").append(dto.getJobTitle()).append("</strong> position.</p>");
        sb.append("<p>After careful review, we have decided not to proceed with your application at this time.</p>");

        if (dto.getStrengths() != null || dto.getWeaknesses() != null || dto.getImprovementTips() != null) {
            sb.append("<h3>AI-Powered Feedback</h3>");
            sb.append("<p>To help you in your future job search, here is some personalized feedback based on your application:</p>");
            
            if (dto.getStrengths() != null) {
                sb.append("<h4>✅ Strengths</h4>");
                sb.append("<p>").append(dto.getStrengths()).append("</p>");
            }
            
            if (dto.getWeaknesses() != null) {
                sb.append("<h4>⚠️ Areas for Improvement</h4>");
                sb.append("<p>").append(dto.getWeaknesses()).append("</p>");
            }
            
            if (dto.getImprovementTips() != null) {
                sb.append("<h4>💡 Tips for Growth</h4>");
                sb.append("<p>").append(dto.getImprovementTips()).append("</p>");
            }
        }

        sb.append("<br><p>We wish you the best in your career journey.</p>");
        sb.append("<p>Best Regards,<br>PramaanHire Team</p>");
        sb.append("</body></html>");
        
        return sb.toString();
    }
}
