package com.pramaanhire.pramaanhire.repository;

import com.pramaanhire.pramaanhire.entity.Job;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface JobRepository extends JpaRepository<Job, Long> {
}
