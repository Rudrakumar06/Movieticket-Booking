package com.project.MovieTicket.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.project.MovieTicket.entity.Show;

public interface ShowRepository extends JpaRepository<Show, Integer> {

    Optional<Show> findByTheatreNameIgnoreCaseAndScreenNumberAndShowTime(
            String theatreName,
            Integer screenNumber,
            LocalDateTime showTime
    );

    boolean existsByTheatreNameIgnoreCaseAndScreenNumberAndShowTime(
            String theatreName,
            Integer screenNumber,
            LocalDateTime showTime
    );

    boolean existsByTheatreNameIgnoreCaseAndScreenNumberAndShowTimeAndIdNot(
            String theatreName,
            Integer screenNumber,
            LocalDateTime showTime,
            Integer id
    );

    List<Show> findByTheatreNameIgnoreCaseAndScreenNumber(
            String theatreName,
            Integer screenNumber
    );

    List<Show> findByTheatreNameIgnoreCaseAndScreenNumberAndIdNot(
            String theatreName,
            Integer screenNumber,
            Integer id
    );

    Optional<Show> findByMovieTitleIgnoreCaseAndTheatreNameIgnoreCaseAndScreenNumberAndShowTime(
            String movieTitle,
            String theatreName,
            Integer screenNumber,
            LocalDateTime showTime
    );
}
