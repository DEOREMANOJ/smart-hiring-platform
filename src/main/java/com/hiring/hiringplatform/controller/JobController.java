package com.hiring.hiringplatform.controller;

import com.hiring.hiringplatform.dto.JobRequest;
import com.hiring.hiringplatform.dto.JobResponse;
import com.hiring.hiringplatform.dto.PageResponse;
import com.hiring.hiringplatform.service.JobService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/jobs")
@RequiredArgsConstructor
public class JobController {

    private final JobService jobService;

    @PostMapping
    public ResponseEntity<JobResponse> createJob(@Valid @RequestBody JobRequest request,
                                                 Authentication authentication) {
        String email = authentication.getName();
        return ResponseEntity.status(HttpStatus.CREATED).body(jobService.createJob(request, email));
    }

    @GetMapping
    public PageResponse<JobResponse> searchJobs(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) Double minSalary,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size) {
        return jobService.searchJobs(keyword, location, minSalary, page, size);
    }

    @GetMapping("/mine")
    public List<JobResponse> myJobs(Authentication authentication) {
        return jobService.getMyJobs(authentication.getName());
    }
}