package com.hiring.hiringplatform.service;

import com.hiring.hiringplatform.dto.RegisterRequest;
import com.hiring.hiringplatform.entity.Role;
import com.hiring.hiringplatform.entity.User;
import com.hiring.hiringplatform.exception.BadRequestException;
import com.hiring.hiringplatform.exception.DuplicateResourceException;
import com.hiring.hiringplatform.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public User register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("Email already registered");
        }
        Role role = request.getRole() != null ? request.getRole() : Role.CANDIDATE;
        if (role == Role.ADMIN) {
            throw new BadRequestException("You cannot register as ADMIN");
        }
        User user = new User();
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(role);
        return userRepository.save(user);
    }
}