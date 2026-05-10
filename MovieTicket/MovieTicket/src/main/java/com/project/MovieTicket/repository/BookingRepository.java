package com.project.MovieTicket.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.project.MovieTicket.entity.Booking;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface BookingRepository extends JpaRepository<Booking, Integer> {

    Optional<Booking> findByUserNameIgnoreCaseAndEmailIgnoreCaseAndShow_TheatreNameIgnoreCaseAndShow_ScreenNumberAndShow_ShowTimeAndNumberOfSeats(
            String userName,
            String email,
            String theatreName,
            Integer screenNumber,
            LocalDateTime showTime,
            Integer numberOfSeats
    );

    List<Booking> findByUserNameIgnoreCase(String userName);

    List<Booking> findByShow_MovieTitleIgnoreCase(String movieTitle);
}
