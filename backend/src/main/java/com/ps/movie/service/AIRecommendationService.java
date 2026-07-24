package com.ps.movie.service;

import com.ps.movie.entity.Booking;
import com.ps.movie.entity.Movie;
import com.ps.movie.entity.User;
import com.ps.movie.repository.BookingRepository;
import com.ps.movie.repository.MovieRepository;
import com.ps.movie.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class AIRecommendationService {

    private final UserRepository userRepository;
    private final BookingRepository bookingRepository;
    private final MovieRepository movieRepository;
    private final RedisTemplate<String, Object> redisTemplate;

    private static final String CACHE_KEY_PREFIX = "recommendations:";
    private static final long CACHE_TTL_HOURS = 24;

    /**
     * AI-powered movie recommendation engine
     * Uses collaborative filtering and content-based filtering
     */
    @Async
    public void updateUserPreferences(UUID userId) {
        try {
            User user = userRepository.findById(userId).orElse(null);
            if (user == null) return;

            List<Booking> userBookings = bookingRepository.findBookingsByUserIdOrderByDate(userId);

            Map<String, Long> genreCounts = userBookings.stream()
                    .map(b -> b.getShow().getMovie().getGenre())
                    .collect(Collectors.groupingBy(g -> g, Collectors.counting()));

            Map<String, Long> languageCounts = userBookings.stream()
                    .flatMap(b -> b.getShow().getMovie().getLanguages().stream())
                    .collect(Collectors.groupingBy(l -> l, Collectors.counting()));

            String cacheKey = CACHE_KEY_PREFIX + "user:" + userId;
            Map<String, Object> userProfile = new HashMap<>();
            userProfile.put("genrePreferences", genreCounts);
            userProfile.put("languagePreferences", languageCounts);
            userProfile.put("totalBookings", userBookings.size());
            userProfile.put("lastUpdated", System.currentTimeMillis());

            redisTemplate.opsForHash().putAll(cacheKey, userProfile);
            redisTemplate.expire(cacheKey, CACHE_TTL_HOURS, TimeUnit.HOURS);

            log.info("Updated AI preferences for user: {}", userId);
        } catch (Exception e) {
            log.error("Error updating user preferences: {}", e.getMessage());
        }
    }

    /**
     * Get personalized movie recommendations for a user
     */
    public List<Map<String, Object>> getRecommendations(UUID userId, UUID cityId) {
        String cacheKey = CACHE_KEY_PREFIX + "reco:" + userId;
        List<Map<String, Object>> cached = (List<Map<String, Object>>) redisTemplate.opsForValue().get(cacheKey);

        if (cached != null && !cached.isEmpty()) {
            return cached;
        }

        User user = userRepository.findById(userId).orElse(null);
        Map<String, Object> userProfile = getUserProfile(userId);

        List<Movie> allMovies = movieRepository.findByIsActiveTrue();

        List<ScoredMovie> scoredMovies = allMovies.stream()
                .map(movie -> new ScoredMovie(movie, calculateScore(movie, userProfile)))
                .sorted(Comparator.comparingDouble(ScoredMovie::score).reversed())
                .limit(20)
                .collect(Collectors.toList());

        List<Map<String, Object>> recommendations = scoredMovies.stream()
                .map(sm -> {
                    Map<String, Object> rec = new HashMap<>();
                    rec.put("movieId", sm.movie().getId().toString());
                    rec.put("title", sm.movie().getTitle());
                    rec.put("genre", sm.movie().getGenre());
                    rec.put("rating", sm.movie().getRating());
                    rec.put("score", sm.score());
                    rec.put("reason", getRecommendationReason(sm.movie(), userProfile));
                    return rec;
                })
                .collect(Collectors.toList());

        redisTemplate.opsForValue().set(cacheKey, recommendations, CACHE_TTL_HOURS, TimeUnit.HOURS);
        return recommendations;
    }

    /**
     * Content-based scoring using movie attributes
     */
    private double calculateScore(Movie movie, Map<String, Object> userProfile) {
        double score = 0.0;

        if (userProfile == null) {
            return movie.getRating() != null ? movie.getRating() : 5.0;
        }

        @SuppressWarnings("unchecked")
        Map<String, Long> genrePrefs = (Map<String, Long>) userProfile.get("genrePreferences");
        if (genrePrefs != null && genrePrefs.containsKey(movie.getGenre())) {
            score += genrePrefs.get(movie.getGenre()) * 2.0;
        }

        @SuppressWarnings("unchecked")
        Map<String, Long> langPrefs = (Map<String, Long>) userProfile.get("languagePreferences");
        if (langPrefs != null) {
            long langMatch = movie.getLanguages().stream()
                    .filter(langPrefs::containsKey)
                    .count();
            score += langMatch * 1.5;
        }

        if (movie.getRating() != null) {
            score += movie.getRating();
        }

        long daysSinceRelease = java.time.temporal.ChronoUnit.DAYS.between(
                movie.getReleaseDate(), java.time.LocalDate.now());
        if (daysSinceRelease <= 7) {
            score += 3.0;
        } else if (daysSinceRelease <= 30) {
            score += 1.0;
        }

        return score;
    }

    private Map<String, Object> getUserProfile(UUID userId) {
        String cacheKey = CACHE_KEY_PREFIX + "user:" + userId;
        Map<Object, Object> data = redisTemplate.opsForHash().entries(cacheKey);

        if (data.isEmpty()) {
            return null;
        }

        Map<String, Object> profile = new HashMap<>();
        data.forEach((k, v) -> profile.put(k.toString(), v));
        return profile;
    }

    private String getRecommendationReason(Movie movie, Map<String, Object> userProfile) {
        if (userProfile == null) return "Popular movie";

        @SuppressWarnings("unchecked")
        Map<String, Long> genrePrefs = (Map<String, Long>) userProfile.get("genrePreferences");
        if (genrePrefs != null && genrePrefs.containsKey(movie.getGenre())) {
            return "Based on your interest in " + movie.getGenre();
        }

        return "Trending in your preferred genres";
    }

    private record ScoredMovie(Movie movie, double score) {}
}
