package com.hiring.hiringplatform.dto;

import com.hiring.hiringplatform.entity.ApplicationStatus;

import java.time.LocalDateTime;

public record ApplicationResponse(Long id, Long jobId, String jobTitle, String location,
                                  String candidateName, String candidateEmail,
                                  ApplicationStatus status, LocalDateTime appliedAt) {
}