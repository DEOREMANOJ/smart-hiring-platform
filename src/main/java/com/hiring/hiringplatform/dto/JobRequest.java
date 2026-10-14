package com.hiring.hiringplatform.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class JobRequest {

    @NotBlank(message = "Title is required")
    private String title;

    private String description;

    @NotBlank(message = "Location is required")
    private String location;

    @Positive(message = "Salary must be positive")
    private Double salary;

    private String skills;

    // Temporary: after JWT login (Day 3) we take the recruiter from the token instead
    @NotNull(message = "recruiterId is required")
    private Long recruiterId;
}