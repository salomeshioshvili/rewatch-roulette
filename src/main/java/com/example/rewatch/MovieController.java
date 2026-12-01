package com.example.rewatch;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.atomic.AtomicLong;
import java.time.temporal.ChronoUnit;

@RestController
public class MovieController {

    private final List<LoggedMovie> movies = new ArrayList<>();
    private final AtomicLong nextId = new AtomicLong(1);
    private final Random random = new Random();

    public MovieController() {
        add("Coco", 9, "sad", LocalDate.now().minusYears(2));
        add("The Princess Bride", 10, "cozy", LocalDate.now().minusYears(3));
        add("Mad Max: Fury Road", 8, "hyped", LocalDate.now().minusMonths(18));
        add("Spirited Away", 9, "nostalgic", LocalDate.now().minusYears(4));
        add("Toy Story", 8, "nostalgic", LocalDate.now().minusYears(2));
        add("Cats", 3, "cozy", LocalDate.now().minusYears(5));
        add("Inception", 9, "hyped", LocalDate.now().minusMonths(2));
        add("Paddington 2", 10, "cozy", LocalDate.now().minusDays(20));
    }

    private void add(String title, int rating, String mood, LocalDate lastWatched) {
        movies.add(new LoggedMovie(nextId.getAndIncrement(), title, rating, mood, lastWatched));
    }

    private LoggedMovie find(Long id) {
        return movies.stream()
                .filter(m -> m.getId().equals(id))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "No movie with id " + id));
    }

    private boolean isFavoriteAndNeglected(LoggedMovie m) {
        boolean favorite = m.getRating() >= 8;
        boolean neglected = m.getLastWatched().isBefore(LocalDate.now().minusYears(1));
        return favorite && neglected;
    }

    // 1. list all
    @GetMapping("/api/movies")
    public List<LoggedMovie> getAll() {
        return movies;
    }

    // 2. create
    @PostMapping("/api/movies")
    @ResponseStatus(HttpStatus.CREATED)
    public LoggedMovie create(@Valid @RequestBody LoggedMovie movie) {
        movie.setId(nextId.getAndIncrement());
        if (movie.getLastWatched() == null) {
            movie.setLastWatched(LocalDate.now());
        }
        movies.add(movie);
        return movie;
    }

    // 3. get one
    @GetMapping("/api/movies/{id}")
    public LoggedMovie getOne(@PathVariable Long id) {
        return find(id);
    }

    // 4. mark as rewatched today
    @PutMapping("/api/movies/{id}/rewatched")
    public LoggedMovie rewatched(@PathVariable Long id) {
        LoggedMovie m = find(id);
        m.setLastWatched(LocalDate.now());
        return m;
    }

    // 5. overdue favorites
    @GetMapping("/api/rewatch/overdue")
    public List<OverdueMovie> overdue() {
        return movies.stream()
                .filter(this::isFavoriteAndNeglected)
                .map(m -> new OverdueMovie(m.getId(), m.getTitle(), m.getRating(), m.getMood(),
                        m.getLastWatched(),
                        ChronoUnit.DAYS.between(m.getLastWatched(), LocalDate.now())))
                .toList();
    }

    // 6. random pick, optionally filtered by mood
    @GetMapping("/api/rewatch")
    public LoggedMovie rewatch(@RequestParam(required = false) String mood) {
        List<LoggedMovie> candidates = movies.stream()
                .filter(this::isFavoriteAndNeglected)
                .filter(m -> mood == null || (m.getMood() != null && m.getMood().equalsIgnoreCase(mood)))
                .toList();

        if (candidates.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "You have no neglected favorites. Go watch something new.");
        }
        return candidates.get(random.nextInt(candidates.size()));
    }

    // 7. delete
    @DeleteMapping("/api/movies/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        movies.remove(find(id));
    }

    public record OverdueMovie(Long id, String title, int rating, String mood,
                               LocalDate lastWatched, long daysSinceWatched) {}
}

