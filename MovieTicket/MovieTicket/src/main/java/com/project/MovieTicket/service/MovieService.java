package com.project.MovieTicket.service;

import com.project.MovieTicket.entity.Movie;
import com.project.MovieTicket.repository.MovieRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;

@Service
public class MovieService {

    private final MovieRepository movieRepository;

    public MovieService(MovieRepository movieRepository) {
        this.movieRepository = movieRepository;
    }

    public Movie addMovie(Movie movie) {
        return movieRepository.save(movie);
    }

    public List<Movie> getAllMovies() {
        return movieRepository.findAll();
    }

    public Movie updateMovie(Integer id, Movie movieDetails) {
        Movie movie = movieRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Movie not found with id: " + id));

        movie.setTitle(movieDetails.getTitle());
        movie.setGenre(movieDetails.getGenre());
        movie.setDuration(movieDetails.getDuration());
        movie.setLanguage(movieDetails.getLanguage());

        return movieRepository.save(movie);
    }

    public void deleteMovie(Integer id) {
        if (!movieRepository.existsById(id)) {
            throw new NoSuchElementException("Movie not found with id: " + id);
        }
        movieRepository.deleteById(id);
    }

    public void deleteMovieByTitle(String title) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Movie title is required");
        }

        Movie movie = movieRepository.findByTitleIgnoreCase(title.trim())
                .orElseThrow(() -> new NoSuchElementException("Movie not found with title: " + title));

        movieRepository.delete(movie);
    }

    public Integer getMovieIDbyTitle(String name) {
        return movieRepository.findByTitleIgnoreCase(name)
                .map(Movie::getId)
                .orElseThrow(() -> new NoSuchElementException("Movie not found with title: " + name));
    }


}
