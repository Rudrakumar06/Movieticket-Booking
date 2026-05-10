package com.project.MovieTicket.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.project.MovieTicket.entity.Movie;

import java.util.Optional;

public interface MovieRepository extends JpaRepository<Movie, Integer> {
    Optional<Movie> findByTitleIgnoreCase(String title);
}
