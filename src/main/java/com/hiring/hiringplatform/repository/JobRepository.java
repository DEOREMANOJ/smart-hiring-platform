package com.hiring.hiringplatform.repository;

import com.hiring.hiringplatform.entity.Job;
import com.hiring.hiringplatform.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface JobRepository extends JpaRepository<Job, Long> {

    @Query("""
            SELECT j FROM Job j
            WHERE (:keyword IS NULL
                   OR LOWER(j.title) LIKE LOWER(CONCAT('%', :keyword, '%'))
                   OR LOWER(j.skills) LIKE LOWER(CONCAT('%', :keyword, '%')))
              AND (:location IS NULL
                   OR LOWER(j.location) LIKE LOWER(CONCAT('%', :location, '%')))
              AND (:minSalary IS NULL OR j.salary >= :minSalary)
            """)
    Page<Job> search(@Param("keyword") String keyword,
                     @Param("location") String location,
                     @Param("minSalary") Double minSalary,
                     Pageable pageable);

    List<Job> findByRecruiterOrderByCreatedAtDesc(User recruiter);
}