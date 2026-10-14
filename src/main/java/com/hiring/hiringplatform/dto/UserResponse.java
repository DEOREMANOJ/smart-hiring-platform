package com.hiring.hiringplatform.dto;

import com.hiring.hiringplatform.entity.Role;

public record UserResponse(Long id, String name, String email, Role role) {
}