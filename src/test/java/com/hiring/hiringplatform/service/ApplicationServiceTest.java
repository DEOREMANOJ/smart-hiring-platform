package com.hiring.hiringplatform.service;

import com.hiring.hiringplatform.entity.Application;
import com.hiring.hiringplatform.entity.ApplicationStatus;
import com.hiring.hiringplatform.entity.Job;
import com.hiring.hiringplatform.entity.User;
import com.hiring.hiringplatform.exception.BadRequestException;
import com.hiring.hiringplatform.exception.ForbiddenException;
import com.hiring.hiringplatform.repository.ApplicationRepository;
import com.hiring.hiringplatform.repository.JobRepository;
import com.hiring.hiringplatform.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ApplicationServiceTest {

    @Mock
    private ApplicationRepository applicationRepository;

    @Mock
    private JobRepository jobRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private ApplicationService applicationService;

    private Application application;

    @BeforeEach
    void setUp() {
        User recruiter = new User();
        recruiter.setEmail("r@example.com");

        User candidate = new User();
        candidate.setName("Cand");
        candidate.setEmail("c@example.com");

        Job job = new Job();
        job.setTitle("Java Developer");
        job.setRecruiter(recruiter);

        application = new Application();
        application.setJob(job);
        application.setCandidate(candidate);
        application.setStatus(ApplicationStatus.APPLIED);

        lenient().when(applicationRepository.findById(1L)).thenReturn(Optional.of(application));
        lenient().when(applicationRepository.save(any(Application.class)))
                .thenAnswer(inv -> inv.getArgument(0));
    }

    @Test
    void appliedToShortlisted_isAllowed() {
        var result = applicationService.updateStatus(1L, ApplicationStatus.SHORTLISTED, "r@example.com");
        assertEquals(ApplicationStatus.SHORTLISTED, result.status());
    }

    @Test
    void appliedToOffered_isBlocked() {
        assertThrows(BadRequestException.class,
                () -> applicationService.updateStatus(1L, ApplicationStatus.OFFERED, "r@example.com"));
    }

    @Test
    void offeredIsFinal() {
        application.setStatus(ApplicationStatus.OFFERED);
        assertThrows(BadRequestException.class,
                () -> applicationService.updateStatus(1L, ApplicationStatus.INTERVIEW, "r@example.com"));
    }

    @Test
    void anyStageCanBeRejected() {
        application.setStatus(ApplicationStatus.INTERVIEW);
        var result = applicationService.updateStatus(1L, ApplicationStatus.REJECTED, "r@example.com");
        assertEquals(ApplicationStatus.REJECTED, result.status());
    }

    @Test
    void otherRecruiter_isForbidden() {
        assertThrows(ForbiddenException.class,
                () -> applicationService.updateStatus(1L, ApplicationStatus.SHORTLISTED, "other@example.com"));
    }
}