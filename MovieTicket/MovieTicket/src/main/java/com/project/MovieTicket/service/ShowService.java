package com.project.MovieTicket.service;

import java.time.LocalDateTime;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.NoSuchElementException;

import com.project.MovieTicket.entity.Booking;
import com.project.MovieTicket.repository.BookingRepository;
import org.springframework.stereotype.Service;

import com.project.MovieTicket.entity.Movie;
import com.project.MovieTicket.entity.Show;
import com.project.MovieTicket.exception.ShowConflictException;
import com.project.MovieTicket.repository.MovieRepository;
import com.project.MovieTicket.repository.ShowRepository;

@Service
public class ShowService {

    private static final LocalTime EARLIEST_SHOW_TIME = LocalTime.of(10, 0);
    private static final LocalTime LATEST_SHOW_TIME = LocalTime.of(22, 30);

    private final ShowRepository showRepository;
    private final MovieRepository movieRepository;
    private final BookingRepository bookingRepository;

    public ShowService(ShowRepository showRepository, MovieRepository movieRepository, BookingRepository bookingRepository) {
        this.showRepository = showRepository;
        this.movieRepository = movieRepository;
        this.bookingRepository = bookingRepository;

    }

    public Show getShowIdbyShowTime(LocalDateTime showTime) {
        return showRepository.findAll().stream()
                .filter(show -> show.getShowTime().equals(showTime))
                .findFirst()
                .orElseThrow(() -> new NoSuchElementException("Show not found with show time: " + showTime));
    }

    public Show addShow(Show show) {
        Movie movie = getMovieByTitle(show.getMovieTitle());
        validateShowSlot(show, movie, null);
        show.setMovie(movie);
        show.setMovieTitle(movie.getTitle());
        return showRepository.save(show);
    }

    public List<Show> getAllShows() {
        return showRepository.findAll();
    }

    public Show updateShow(Integer id, Show showDetails) {
        Show show = showRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Show not found with id: " + id));

        Movie movie = getMovieByTitle(showDetails.getMovieTitle());
        validateShowSlot(showDetails, movie, id);
        show.setMovieTitle(showDetails.getMovieTitle());
        show.setTheatreName(showDetails.getTheatreName());
        show.setScreenNumber(showDetails.getScreenNumber());
        show.setShowTime(showDetails.getShowTime());
        show.setAvailableSeats(showDetails.getAvailableSeats());
        show.setPrice(showDetails.getPrice());
        show.setMovie(movie);
        show.setMovieTitle(movie.getTitle());

        return showRepository.save(show);
    }

    public void deleteShow(Integer id) {
        if (!showRepository.existsById(id)) {
            throw new NoSuchElementException("Show not found with id: " + id);
        }
        List<Booking> l1= bookingRepository.findAll();
            for(Booking b:l1){
                if(b.getShow().getId()==id){
                    throw new ShowConflictException("Cannot delete show with existing bookings");
                }
            }
        showRepository.deleteById(id);
    }

    public void deleteShowByDetails(Show showDetails) {
        if (showDetails.getMovieTitle() == null || showDetails.getMovieTitle().isBlank()) {
            throw new IllegalArgumentException("Movie title is required");
        }
        if (showDetails.getTheatreName() == null || showDetails.getTheatreName().isBlank()) {
            throw new IllegalArgumentException("Theatre name is required");
        }
        if (showDetails.getScreenNumber() == null) {
            throw new IllegalArgumentException("Screen number is required");
        }
        if (showDetails.getShowTime() == null) {
            throw new IllegalArgumentException("Show time is required");
        }

        Show show = showRepository
                .findByMovieTitleIgnoreCaseAndTheatreNameIgnoreCaseAndScreenNumberAndShowTime(
                        showDetails.getMovieTitle().trim(),
                        showDetails.getTheatreName().trim(),
                        showDetails.getScreenNumber(),
                        showDetails.getShowTime()
                )
                .orElseThrow(() -> new NoSuchElementException(
                        "Show not found for movie "
                                + showDetails.getMovieTitle()
                                + " in theatre "
                                + showDetails.getTheatreName()
                                + ", screen "
                                + showDetails.getScreenNumber()
                                + " at "
                                + showDetails.getShowTime()
                ));

        deleteShow(show.getId());
    }

    private Movie getMovieByTitle(String movieTitle) {
        return movieRepository.findByTitleIgnoreCase(movieTitle)
                .orElseThrow(() -> new NoSuchElementException("Movie not found with title: " + movieTitle));
    }

    private void validateShowSlot(Show show, Movie movie, Integer currentShowId) {
        if (show.getTheatreName() == null || show.getTheatreName().isBlank()) {
            throw new IllegalArgumentException("Theatre name is required");
        }
        if (show.getScreenNumber() == null) {
            throw new IllegalArgumentException("Screen number is required");
        }
        if (show.getShowTime() == null) {
            throw new IllegalArgumentException("Show time is required");
        }
        if (show.getShowTime().toLocalDate().isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Show date cannot be before the current date");
        }
        if (movie.getDuration() == null || movie.getDuration() <= 0) {
            throw new IllegalArgumentException("Movie duration must be greater than 0");
        }
        if (show.getShowTime().toLocalTime().isBefore(EARLIEST_SHOW_TIME)) {
            throw new IllegalArgumentException("Show start time must be at or after 10:00 AM");
        }
        if (show.getShowTime().toLocalTime().isAfter(LATEST_SHOW_TIME)) {
            throw new IllegalArgumentException("Last show can only be scheduled up to 10:30 PM");
        }

        String theatreName = show.getTheatreName().trim();
        boolean conflict = currentShowId == null
                ? showRepository.existsByTheatreNameIgnoreCaseAndScreenNumberAndShowTime(
                        theatreName,
                        show.getScreenNumber(),
                        show.getShowTime())
                : showRepository.existsByTheatreNameIgnoreCaseAndScreenNumberAndShowTimeAndIdNot(
                        theatreName,
                        show.getScreenNumber(),
                        show.getShowTime(),
                        currentShowId);

     
        if (conflict) {
            throw new ShowConflictException(
                    "Another show is already scheduled for theatre "
                            + theatreName
                            + ", screen "
                            + show.getScreenNumber()
                            + " at "
                            + show.getShowTime()
            );
        }

        validateShowGap(show, movie, theatreName, currentShowId);
    }

    private void validateShowGap(Show newShow, Movie movie, String theatreName, Integer currentShowId) {
        List<Show> existingShows = currentShowId == null
                ? showRepository.findByTheatreNameIgnoreCaseAndScreenNumber(theatreName, newShow.getScreenNumber())
                : showRepository.findByTheatreNameIgnoreCaseAndScreenNumberAndIdNot(
                        theatreName,
                        newShow.getScreenNumber(),
                        currentShowId
                );

        LocalDateTime newStart = newShow.getShowTime();
        LocalDateTime newEnd = newStart.plusMinutes(movie.getDuration()).plusMinutes(30);

        for (Show existingShow : existingShows) {
            Movie existingMovie = existingShow.getMovie();
            if (existingMovie == null || existingMovie.getDuration() == null || existingMovie.getDuration() <= 0) {
                continue;
            }

            LocalDateTime existingStart = existingShow.getShowTime();
            LocalDateTime existingEnd = existingStart.plusMinutes(existingMovie.getDuration()).plusMinutes(30);

          
            if (newStart.isBefore(existingEnd) && existingStart.isBefore(newEnd)) {
                throw new ShowConflictException(
                        "Screen "
                                + newShow.getScreenNumber()
                                + " in theatre "
                                + theatreName
                                + " is blocked by another show from "
                                + existingStart
                                + " to "
                                + existingEnd
                                + ". Next show must start after "
                                + existingEnd
                );
            }
        }
    }
}
