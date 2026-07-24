package com.ps.movie.controller;

import com.ps.movie.dto.ApiResponse;
import com.ps.movie.service.AIRecommendationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/recommendations")
@RequiredArgsConstructor
@Tag(name = "Recommendations", description = "AI-powered movie recommendations")
public class RecommendationController {

    private final AIRecommendationService recommendationService;

    @GetMapping("/user/{userId}")
    @Operation(summary = "Get personalized recommendations for a user")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getRecommendations(
            @PathVariable UUID userId,
            @RequestParam UUID cityId) {
        List<Map<String, Object>> recommendations = recommendationService.getRecommendations(userId, cityId);
        return ResponseEntity.ok(ApiResponse.success(recommendations));
    }
}
