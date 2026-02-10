package com.pramaanhire.pramaanhire.repository;

import com.pramaanhire.pramaanhire.entity.Application;
import com.pramaanhire.pramaanhire.enums.ApplicationStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ApplicationRepository extends JpaRepository<Application, Long> {
    Optional<Application> findByJob_IdAndCandidate_Id(Long jobId, Long candidateId);

    List<Application> findByCandidate_Id(Long candidateId);

    List<Application> findByJob_Id(Long jobId);

    List<Application> findByStatus(ApplicationStatus status);

}