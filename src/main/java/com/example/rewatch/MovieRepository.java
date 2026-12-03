package com.example.rewatch;

import org.springframework.data.jpa.repository.JpaRepository;

// Spring writes the SQL for us: findAll, findById, save, delete, count...
public interface MovieRepository extends JpaRepository<LoggedMovie, Long> {
}
