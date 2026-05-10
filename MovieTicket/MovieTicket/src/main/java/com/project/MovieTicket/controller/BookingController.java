package com.project.MovieTicket.controller;

import com.project.MovieTicket.dto.BookingReq;
import com.project.MovieTicket.entity.Booking;
import com.project.MovieTicket.entity.Show;
import com.project.MovieTicket.entity.User;
import com.project.MovieTicket.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import com.project.MovieTicket.service.BookingService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/bookings")
public class BookingController {


    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @GetMapping
    public ResponseEntity<List<Booking>> getAllBookings() {
        return ResponseEntity.ok(bookingService.getAllBookings());
    }

    @PostMapping("/add")
    public ResponseEntity<Booking> bookTicket(@RequestBody BookingReq request) {
        Booking booking = new Booking();
        Show show = new Show();
        show.setTheatreName(request.getTheatreName());
        show.setScreenNumber(request.getScreenNumber());
        show.setShowTime(request.getShowTime());
        booking.setShow(show);
        booking.setUserName(request.getUserName());
        booking.setEmail(request.getEmail());
        booking.setNumberOfSeats(request.getNumberOfSeats());
        return ResponseEntity.status(HttpStatus.CREATED).body(bookingService.addBooking(booking));
    }

    @DeleteMapping("/delete")
    public ResponseEntity<String> deleteBooking(@RequestBody BookingReq request) {
        bookingService.deleteBooking(request);
        return ResponseEntity.ok("Booking deleted successfully");
    }


}
