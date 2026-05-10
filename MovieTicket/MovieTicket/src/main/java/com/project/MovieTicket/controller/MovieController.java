package com.project.MovieTicket.controller;

import com.project.MovieTicket.entity.Movie;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import com.project.MovieTicket.service.MovieService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/movies")
public class MovieController {


    private final MovieService movieService;

    public MovieController(MovieService movieService) {
        this.movieService = movieService;
    }

    @GetMapping
    public ResponseEntity<List<Movie>> getAllMovies() {
        return ResponseEntity.ok(movieService.getAllMovies());
    }

    @PostMapping("/add")
    public ResponseEntity<Movie> addMovie(@RequestBody Movie movie) {
        return ResponseEntity.status(HttpStatus.CREATED).body(movieService.addMovie(movie));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Movie> updateMovie(@PathVariable Integer id, @RequestBody Movie movie) {
        return ResponseEntity.ok(movieService.updateMovie(id, movie));
    }

    @DeleteMapping("/delete")
    public ResponseEntity<String> deleteMovie(@RequestBody Map<String, String> request) {
        String title = request.get("movieTitle");
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("movieTitle is required");
        }

        movieService.deleteMovieByTitle(title);
        return ResponseEntity.ok("Movie deleted successfully");
    }


}
