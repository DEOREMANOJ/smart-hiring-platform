package com.hiring.hiringplatform.dto;

import java.util.List;

public record MatchResponse(Long jobId, String jobTitle, int score,
                            List<String> matchedSkills, List<String> missingSkills) {
}