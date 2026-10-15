package com.hiring.hiringplatform.service;

import com.hiring.hiringplatform.dto.JobRequest;
import com.hiring.hiringplatform.dto.JobResponse;
import com.hiring.hiringplatform.entity.Job;
import com.hiring.hiringplatform.entity.Role;
import com.hiring.hiringplatform.entity.User;
import com.hiring.hiringplatform.exception.BadRequestException;
import com.hiring.hiringplatform.exception.ResourceNotFoundException;
import com.hiring.hiringplatform.repository.JobRepository;
import com.hiring.hiringplatform.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class JobService {

    private final JobRepository jobRepository;
    private final UserRepository userRepository;

    public JobResponse createJob(JobRequest request, String recruiterEmail) {
        User recruiter = userRepository.findByEmail(recruiterEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Recruiter not found"));

        if (recruiter.getRole() != Role.RECRUITER) {
            throw new BadRequestException("Only recruiters can post jobs");
        }

        Job job = new Job();
        job.setTitle(request.getTitle());
        job.setDescription(request.getDescription());
        job.setLocation(request.getLocation());
        job.setSalary(request.getSalary());
        job.setSkills(request.getSkills());
        job.setRecruiter(recruiter);

        return toResponse(jobRepository.save(job));
    }

    @Transactional(readOnly = true)
    public List<JobResponse> getAllJobs() {
        return jobRepository.findAll().stream().map(this::toResponse).toList();
    }

    private JobResponse toResponse(Job job) {
        return new JobResponse(job.getId(), job.getTitle(), job.getDescription(),
                job.getLocation(), job.getSalary(), job.getSkills(),
                job.getRecruiter().getName(), job.getCreatedAt());
    }
}