package com.hiring.hiringplatform.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SkillsRequest {

    @NotBlank(message = "Skills are required")
    @Size(max = 1000, message = "Skills must be at most 1000 characters")
    private String skills;
}