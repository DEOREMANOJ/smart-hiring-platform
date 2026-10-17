package com.hiring.hiringplatform.service;

import com.hiring.hiringplatform.dto.ApplicationResponse;
import com.hiring.hiringplatform.entity.Application;
import com.hiring.hiringplatform.entity.ApplicationStatus;
import com.hiring.hiringplatform.entity.Job;
import com.hiring.hiringplatform.entity.Role;
import com.hiring.hiringplatform.entity.User;
import com.hiring.hiringplatform.exception.BadRequestException;
import com.hiring.hiringplatform.exception.DuplicateResourceException;
import com.hiring.hiringplatform.exception.ForbiddenException;
import com.hiring.hiringplatform.exception.ResourceNotFoundException;
import com.hiring.hiringplatform.repository.ApplicationRepository;
import com.hiring.hiringplatform.repository.JobRepository;
import com.hiring.hiringplatform.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ApplicationService {

    private final ApplicationRepository applicationRepository;
    private final JobRepository jobRepository;
    private final UserRepository userRepository;

    @Transactional
    public ApplicationResponse apply(Long jobId, String candidateEmail) {
        User candidate = userRepository.findByEmail(candidateEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (candidate.getRole() != Role.CANDIDATE) {
            throw new BadRequestException("Only candidates can apply to jobs");
        }

        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found"));

        if (applicationRepository.existsByCandidateAndJob(candidate, job)) {
            throw new DuplicateResourceException("You have already applied to this job");
        }

        Application application = new Application();
        application.setCandidate(candidate);
        application.setJob(job);

        return toResponse(applicationRepository.save(application));
    }

    @Transactional(readOnly = true)
    public List<ApplicationResponse> getMyApplications(String candidateEmail) {
        User candidate = userRepository.findByEmail(candidateEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        return applicationRepository.findByCandidateOrderByAppliedAtDesc(candidate)
                .stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<ApplicationResponse> getApplicants(Long jobId, String recruiterEmail) {
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found"));

        if (!job.getRecruiter().getEmail().equals(recruiterEmail)) {
            throw new ForbiddenException("You can only view applicants of your own jobs");
        }

        return applicationRepository.findByJobOrderByAppliedAtDesc(job)
                .stream().map(this::toResponse).toList();
    }

    @Transactional
    public ApplicationResponse updateStatus(Long applicationId, ApplicationStatus newStatus,
                                            String recruiterEmail) {
        Application application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found"));

        if (!application.getJob().getRecruiter().getEmail().equals(recruiterEmail)) {
            throw new ForbiddenException("You can only update applications of your own jobs");
        }

        ApplicationStatus current = application.getStatus();
        if (!isValidTransition(current, newStatus)) {
            throw new BadRequestException("Cannot change status from " + current + " to " + newStatus);
        }

        application.setStatus(newStatus);
        return toResponse(applicationRepository.save(application));
    }

    private boolean isValidTransition(ApplicationStatus from, ApplicationStatus to) {
        return switch (from) {
            case APPLIED -> to == ApplicationStatus.SHORTLISTED || to == ApplicationStatus.REJECTED;
            case SHORTLISTED -> to == ApplicationStatus.INTERVIEW || to == ApplicationStatus.REJECTED;
            case INTERVIEW -> to == ApplicationStatus.OFFERED || to == ApplicationStatus.REJECTED;
            case OFFERED, REJECTED -> false;
        };
    }

    private ApplicationResponse toResponse(Application a) {
        return new ApplicationResponse(a.getId(), a.getJob().getId(), a.getJob().getTitle(),
                a.getJob().getLocation(), a.getCandidate().getName(), a.getCandidate().getEmail(),
                a.getStatus(), a.getAppliedAt());
    }
}