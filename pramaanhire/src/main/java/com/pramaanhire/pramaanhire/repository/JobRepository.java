package com.pramaanhire.pramaanhire.repository;

import com.pramaanhire.pramaanhire.entity.Job;
import com.pramaanhire.pramaanhire.enums.JobStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface JobRepository extends JpaRepository<Job, Long> {
    List<Job> findByStatus(JobStatus status);

    List<Job> findByHr_Id(Long hrId);

    List<Job> findByStatusAndIsActiveTrue(JobStatus status);
}