package com.hiring.hiringplatform.dto;

import com.hiring.hiringplatform.entity.Role;

public record LoginResponse(String token, Long id, String name, String email, Role role) {
}