package com.project.MovieTicket.controller;

import com.project.MovieTicket.dto.ShowReq;
import com.project.MovieTicket.entity.Show;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import com.project.MovieTicket.service.ShowService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/shows")
public class ShowController {

    private final ShowService showService;

    public ShowController(ShowService showService) {
        this.showService = showService;
    }

    @GetMapping
    public ResponseEntity<List<Show>> getAllShows() {
        return ResponseEntity.ok(showService.getAllShows());
    }

    @PostMapping("/add")
    public ResponseEntity<Show> addShow(@RequestBody ShowReq s) {
        Show show = new Show();
        show.setMovieTitle(s.getMovieTitle());
        show.setShowTime(s.getShowTime());
        show.setTheatreName(s.getTheatreName());
        show.setScreenNumber(s.getScreenNumber());
        show.setPrice(s.getPrice());
        show.setAvailableSeats(s.getAvailableSeats());
        return ResponseEntity.status(HttpStatus.CREATED).body(showService.addShow(show));
    }
    @PutMapping("/update")
    public ResponseEntity<Show> updateShow(@RequestBody ShowReq s) {
        Show show = new Show();
        show.setMovieTitle(s.getMovieTitle());
        show.setShowTime(s.getShowTime());
        show.setTheatreName(s.getTheatreName());
        show.setScreenNumber(s.getScreenNumber());
        show.setPrice(s.getPrice());
        show.setAvailableSeats(s.getAvailableSeats());
        int id = showService.getShowIdbyShowTime(s.getShowTime()).getId();
        return ResponseEntity.ok(showService.updateShow(id, show));
    }



    @DeleteMapping("/delete")
    public ResponseEntity<String> deleteShow(@RequestBody ShowReq s) {
        Show show = new Show();
        show.setMovieTitle(s.getMovieTitle());
        show.setTheatreName(s.getTheatreName());
        show.setScreenNumber(s.getScreenNumber());
        show.setShowTime(s.getShowTime());
        showService.deleteShowByDetails(show);
        return ResponseEntity.ok("Show deleted successfully");
    }
}
