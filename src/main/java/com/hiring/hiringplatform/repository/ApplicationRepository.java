package com.hiring.hiringplatform.repository;

import com.hiring.hiringplatform.entity.Application;
import com.hiring.hiringplatform.entity.Job;
import com.hiring.hiringplatform.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ApplicationRepository extends JpaRepository<Application, Long> {
    boolean existsByCandidateAndJob(User candidate, Job job);
    List<Application> findByCandidateOrderByAppliedAtDesc(User candidate);
    List<Application> findByJobOrderByAppliedAtDesc(Job job);
}