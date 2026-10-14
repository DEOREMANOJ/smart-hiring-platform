package com.hiring.hiringplatform.repository;

import com.hiring.hiringplatform.entity.Job;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JobRepository extends JpaRepository<Job, Long> {
}