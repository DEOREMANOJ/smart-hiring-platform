package com.hiring.hiringplatform.controller;

import com.hiring.hiringplatform.dto.ApplicationResponse;
import com.hiring.hiringplatform.service.ApplicationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class ApplicationController {

    private final ApplicationService applicationService;

    @PostMapping("/api/jobs/{jobId}/apply")
    public ResponseEntity<ApplicationResponse> apply(@PathVariable Long jobId,
                                                     Authentication authentication) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(applicationService.apply(jobId, authentication.getName()));
    }

    @GetMapping("/api/applications/my")
    public List<ApplicationResponse> myApplications(Authentication authentication) {
        return applicationService.getMyApplications(authentication.getName());
    }
}