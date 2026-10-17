package com.hiring.hiringplatform.service;

import com.hiring.hiringplatform.dto.MatchResponse;
import com.hiring.hiringplatform.entity.Job;
import com.hiring.hiringplatform.entity.User;
import com.hiring.hiringplatform.exception.BadRequestException;
import com.hiring.hiringplatform.exception.ResourceNotFoundException;
import com.hiring.hiringplatform.repository.JobRepository;
import com.hiring.hiringplatform.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class MatchService {

    private final JobRepository jobRepository;
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public MatchResponse match(Long jobId, String candidateEmail) {
        User candidate = userRepository.findByEmail(candidateEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found"));

        Map<String, String> jobSkills = parse(job.getSkills());
        if (jobSkills.isEmpty()) {
            throw new BadRequestException("This job has no skills listed");
        }

        Set<String> candidateSkills = parse(candidate.getSkills()).keySet();
        if (candidateSkills.isEmpty()) {
            throw new BadRequestException("Add your skills to your profile first");
        }

        List<String> matched = new ArrayList<>();
        List<String> missing = new ArrayList<>();
        for (Map.Entry<String, String> skill : jobSkills.entrySet()) {
            if (candidateSkills.contains(skill.getKey())) {
                matched.add(skill.getValue());
            } else {
                missing.add(skill.getValue());
            }
        }

        int score = (int) Math.round(matched.size() * 100.0 / jobSkills.size());
        return new MatchResponse(job.getId(), job.getTitle(), score, matched, missing);
    }

    // "Java, spring boot ,Java" -> {java=Java, spring boot=spring boot}
    private Map<String, String> parse(String skills) {
        Map<String, String> result = new LinkedHashMap<>();
        if (skills == null) {
            return result;
        }
        for (String part : skills.split(",")) {
            String trimmed = part.trim();
            if (!trimmed.isEmpty()) {
                result.putIfAbsent(trimmed.toLowerCase(), trimmed);
            }
        }
        return result;
    }
}