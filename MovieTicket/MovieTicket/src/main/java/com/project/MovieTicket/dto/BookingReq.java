package com.project.MovieTicket.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class BookingReq {
    private String userName;
    private String email;
    private String theatreName;
    private Integer screenNumber;
    private LocalDateTime showTime;
    private Integer numberOfSeats;
}
