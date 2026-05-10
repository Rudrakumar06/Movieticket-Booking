package com.project.MovieTicket.service;

import com.project.MovieTicket.dto.BookingReq;
import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;

import com.project.MovieTicket.entity.User;
import org.springframework.stereotype.Service;

import com.project.MovieTicket.entity.Booking;
import com.project.MovieTicket.entity.Show;
import com.project.MovieTicket.repository.BookingRepository;
import com.project.MovieTicket.repository.ShowRepository;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BookingService {

    private final UserService userService;
    private final BookingRepository bookingRepository;
    private final ShowRepository showRepository;

    public BookingService(BookingRepository bookingRepository, ShowRepository showRepository, UserService userService) {
        this.userService = userService;
        this.bookingRepository = bookingRepository;
        this.showRepository = showRepository;
    }

    @Transactional
    public Booking addBooking(Booking booking) {
        Show show = resolveShow(booking);
        validateSeatRequest(booking.getNumberOfSeats());

        if (show.getAvailableSeats() < booking.getNumberOfSeats()) {
            throw new RuntimeException("Not enough seats");
        }

        validateBookingIdentity(booking);
        booking.setShow(show);

        User user = userService.findByUsername(booking.getUserName());
        if (!user.getEmail().equals(booking.getEmail()))
        {
            throw new RuntimeException("Please enter the email address you used to register");
        }
        booking.setEmail(booking.getEmail().trim());

        booking.setTotalPrice(show.getPrice() * booking.getNumberOfSeats());
        show.setAvailableSeats(show.getAvailableSeats() - booking.getNumberOfSeats());
        showRepository.save(show);

        return bookingRepository.save(booking);
    }

    public List<Booking> getAllBookings() {
        return bookingRepository.findAll();
    }

    @Transactional
    public void deleteBooking(BookingReq request) {
        validateDeleteRequest(request);

        Booking booking = bookingRepository
                .findByUserNameIgnoreCaseAndEmailIgnoreCaseAndShow_TheatreNameIgnoreCaseAndShow_ScreenNumberAndShow_ShowTimeAndNumberOfSeats(
                        request.getUserName().trim(),
                        request.getEmail().trim(),
                        request.getTheatreName().trim(),
                        request.getScreenNumber(),
                        request.getShowTime(),
                        request.getNumberOfSeats()
                )
                .orElseThrow(() -> new NoSuchElementException(
                        "Booking not found for user "
                                + request.getUserName()
                                + " in theatre "
                                + request.getTheatreName()
                                + ", screen "
                                + request.getScreenNumber()
                                + " at "
                                + request.getShowTime()
                ));

        cancelBooking(booking);
    }


    private Show getShowById(Integer showId) {
        return showRepository.findById(showId)
                .orElseThrow(() -> new NoSuchElementException("Show not found with id: " + showId));
    }

    private Show resolveShow(Booking booking) {
        if (booking.getShow() == null) {
            throw new RuntimeException("Show details are required");
        }

        String theatreName = booking.getShow().getTheatreName();
        Integer screenNumber = booking.getShow().getScreenNumber();
        if (theatreName == null || theatreName.isBlank()) {
            throw new RuntimeException("Theatre name is required");
        }
        if (screenNumber == null) {
            throw new RuntimeException("Screen number is required");
        }
        if (booking.getShow().getShowTime() == null) {
            throw new RuntimeException("Show time is required");
        }

        return showRepository.findByTheatreNameIgnoreCaseAndScreenNumberAndShowTime(
                        theatreName.trim(),
                        screenNumber,
                        booking.getShow().getShowTime()
                )
                .orElseThrow(() -> new NoSuchElementException(
                        "No show found for theatre " + theatreName
                                + ", screen " + screenNumber
                                + " at " + booking.getShow().getShowTime()
                ));
    }

    private void validateSeatRequest(Integer numberOfSeats) {
        if (numberOfSeats == null || numberOfSeats <= 0) {
            throw new RuntimeException("Number of seats must be positive");
        }
        if (numberOfSeats > 10) {
            throw new RuntimeException("Number of seats must be less than or equal to 10");
        }
    }

    private void validateDeleteRequest(BookingReq request) {
        if (request.getUserName() == null || request.getUserName().isBlank()) {
            throw new IllegalArgumentException("User name is required");
        }
        if (request.getEmail() == null || request.getEmail().isBlank()) {
            throw new IllegalArgumentException("Email is required");
        }
        if (request.getTheatreName() == null || request.getTheatreName().isBlank()) {
            throw new IllegalArgumentException("Theatre name is required");
        }
        if (request.getScreenNumber() == null) {
            throw new IllegalArgumentException("Screen number is required");
        }
        if (request.getShowTime() == null) {
            throw new IllegalArgumentException("Show time is required");
        }
        if (request.getNumberOfSeats() == null || request.getNumberOfSeats() <= 0) {
            throw new IllegalArgumentException("Number of seats must be positive");
        }
    }

    private void validateBookingIdentity(Booking booking) {
        if (booking.getUserName() == null || booking.getUserName().isBlank()) {
            throw new IllegalArgumentException("User name is required");
        }
        if (booking.getEmail() == null || booking.getEmail().isBlank()) {
            throw new IllegalArgumentException("Email is required");
        }

        booking.setUserName(booking.getUserName().trim());
        booking.setEmail(booking.getEmail().trim());
    }

    private void validateBookingsCancellable(List<Booking> bookings) {
        for (Booking booking : bookings) {
            validateBookingCancellable(booking);
        }
    }

    private void validateBookingCancellable(Booking booking) {
        LocalDateTime showTime = booking.getShow().getShowTime();
        if (showTime == null) {
            throw new IllegalStateException("Cannot cancel booking because show time is missing");
        }
        if (!showTime.isAfter(LocalDateTime.now())) {
            throw new IllegalStateException(
                    "Booking cannot be cancelled after show time: " + showTime
            );
        }
    }

    private void cancelBooking(Booking booking) {
        validateBookingCancellable(booking);

        Show show = getShowById(booking.getShow().getId());
        show.setAvailableSeats(show.getAvailableSeats() + booking.getNumberOfSeats());
        showRepository.save(show);

        bookingRepository.delete(booking);
    }
}
