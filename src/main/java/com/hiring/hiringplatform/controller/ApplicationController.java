package com.hiring.hiringplatform.controller;

import com.hiring.hiringplatform.dto.ApplicationResponse;
import com.hiring.hiringplatform.service.ApplicationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import com.hiring.hiringplatform.dto.StatusUpdateRequest;
import jakarta.validation.Valid;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class ApplicationController {

	private final ApplicationService applicationService;

	@PostMapping("/api/jobs/{jobId}/apply")
	public ResponseEntity<ApplicationResponse> apply(@PathVariable Long jobId, Authentication authentication) {
		return ResponseEntity.status(HttpStatus.CREATED)
				.body(applicationService.apply(jobId, authentication.getName()));
	}

	@GetMapping("/api/applications/my")
	public List<ApplicationResponse> myApplications(Authentication authentication) {
		return applicationService.getMyApplications(authentication.getName());
	}

	@GetMapping("/api/jobs/{jobId}/applicants")
	public List<ApplicationResponse> applicants(@PathVariable Long jobId, Authentication authentication) {
		return applicationService.getApplicants(jobId, authentication.getName());
	}

	@PatchMapping("/api/applications/{id}/status")
	public ApplicationResponse updateStatus(@PathVariable Long id, @Valid @RequestBody StatusUpdateRequest request,
			Authentication authentication) {
		return applicationService.updateStatus(id, request.getStatus(), authentication.getName());
	}
}