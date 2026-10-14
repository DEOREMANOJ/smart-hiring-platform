package com.hiring.hiringplatform.dto;

import java.time.LocalDateTime;

public record JobResponse(Long id, String title, String description, String location,
                          Double salary, String skills, String recruiterName,
                          LocalDateTime createdAt) {
}