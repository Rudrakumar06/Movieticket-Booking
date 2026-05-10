package com.project.MovieTicket.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ShowReq {

    private String movieTitle;
    private String theatreName;
    private Integer screenNumber;
    private LocalDateTime showTime;
    private Integer availableSeats;
    private Double price;
}
