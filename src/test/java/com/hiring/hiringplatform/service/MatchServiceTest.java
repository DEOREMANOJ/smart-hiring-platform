package com.hiring.hiringplatform.service;

import com.hiring.hiringplatform.dto.MatchResponse;
import com.hiring.hiringplatform.entity.Job;
import com.hiring.hiringplatform.entity.User;
import com.hiring.hiringplatform.exception.BadRequestException;
import com.hiring.hiringplatform.exception.ResourceNotFoundException;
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
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MatchServiceTest {

    @Mock
    private JobRepository jobRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private MatchService matchService;

    private User candidate;
    private Job job;

    @BeforeEach
    void setUp() {
        candidate = new User();
        candidate.setEmail("c@example.com");
        job = new Job();
        job.setTitle("Backend Engineer");
    }

    private void stubFound() {
        when(userRepository.findByEmail("c@example.com")).thenReturn(Optional.of(candidate));
        when(jobRepository.findById(1L)).thenReturn(Optional.of(job));
    }

    @Test
    void partialMatch_returnsRoundedScore() {
        job.setSkills("Java, Spring Boot, Docker");
        candidate.setSkills("java, spring boot, html");
        stubFound();

        MatchResponse result = matchService.match(1L, "c@example.com");

        assertEquals(67, result.score());
        assertEquals(2, result.matchedSkills().size());
        assertEquals("Docker", result.missingSkills().get(0));
    }

    @Test
    void fullMatch_returns100() {
        job.setSkills("Java, MySQL");
        candidate.setSkills("MYSQL,  java ");
        stubFound();

        assertEquals(100, matchService.match(1L, "c@example.com").score());
    }

    @Test
    void noMatch_returnsZero() {
        job.setSkills("SQL, Excel");
        candidate.setSkills("java");
        stubFound();

        assertEquals(0, matchService.match(1L, "c@example.com").score());
    }

    @Test
    void candidateWithoutSkills_throwsBadRequest() {
        job.setSkills("Java");
        candidate.setSkills(null);
        stubFound();

        assertThrows(BadRequestException.class, () -> matchService.match(1L, "c@example.com"));
    }

    @Test
    void jobNotFound_throwsNotFound() {
        when(userRepository.findByEmail("c@example.com")).thenReturn(Optional.of(candidate));
        when(jobRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> matchService.match(99L, "c@example.com"));
    }
}