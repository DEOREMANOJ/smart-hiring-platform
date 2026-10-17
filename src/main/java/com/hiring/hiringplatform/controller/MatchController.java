package com.hiring.hiringplatform.controller;

import com.hiring.hiringplatform.dto.MatchResponse;
import com.hiring.hiringplatform.service.MatchService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
public class MatchController {

    private final MatchService matchService;

    @GetMapping("/api/jobs/{jobId}/match")
    public MatchResponse match(@PathVariable Long jobId, Authentication authentication) {
        return matchService.match(jobId, authentication.getName());
    }
}