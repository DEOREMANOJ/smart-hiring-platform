package com.hiring.hiringplatform.service;

import com.hiring.hiringplatform.dto.ProfileResponse;
import com.hiring.hiringplatform.entity.User;
import com.hiring.hiringplatform.exception.ResourceNotFoundException;
import com.hiring.hiringplatform.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ProfileService {

    private final UserRepository userRepository;

    public ProfileResponse getProfile(String email) {
        return toResponse(findUser(email));
    }

    public ProfileResponse updateSkills(String email, String skills) {
        User user = findUser(email);
        user.setSkills(skills.trim());
        return toResponse(userRepository.save(user));
    }

    private User findUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    private ProfileResponse toResponse(User u) {
        return new ProfileResponse(u.getId(), u.getName(), u.getEmail(), u.getRole(), u.getSkills());
    }
}