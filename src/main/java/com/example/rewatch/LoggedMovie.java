package com.example.rewatch;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import java.time.LocalDate;

@Entity
public class LoggedMovie {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    private String title;

    @Min(1)
    @Max(10)
    private int rating;

    private String mood;

    private LocalDate lastWatched;

    public LoggedMovie() {}

    public LoggedMovie(Long id, String title, int rating, String mood, LocalDate lastWatched) {
        this.id = id;
        this.title = title;
        this.rating = rating;
        this.mood = mood;
        this.lastWatched = lastWatched;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public int getRating() { return rating; }
    public void setRating(int rating) { this.rating = rating; }

    public String getMood() { return mood; }
    public void setMood(String mood) { this.mood = mood; }

    public LocalDate getLastWatched() { return lastWatched; }
    public void setLastWatched(LocalDate lastWatched) { this.lastWatched = lastWatched; }
}