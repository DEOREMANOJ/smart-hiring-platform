package com.hiring.hiringplatform.controller;

import com.hiring.hiringplatform.dto.ProfileResponse;
import com.hiring.hiringplatform.dto.SkillsRequest;
import com.hiring.hiringplatform.service.ProfileService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/profile")
@RequiredArgsConstructor
public class ProfileController {

    private final ProfileService profileService;

    @GetMapping
    public ProfileResponse getProfile(Authentication authentication) {
        return profileService.getProfile(authentication.getName());
    }

    @PutMapping("/skills")
    public ProfileResponse updateSkills(@Valid @RequestBody SkillsRequest request,
                                        Authentication authentication) {
        return profileService.updateSkills(authentication.getName(), request.getSkills());
    }
}