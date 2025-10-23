package com.example.moviebooking.Controller;

import java.util.List;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.moviebooking.Repository.MovieRepository;
import com.example.moviebooking.Repository.ShowRepository;
import com.example.moviebooking.entity.Movie;
import com.example.moviebooking.entity.Show;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final MovieRepository movieRepository;
    private final ShowRepository showRepository;

    public AdminController(MovieRepository movieRepository, ShowRepository showRepository) {
        this.movieRepository = movieRepository;
        this.showRepository = showRepository;
    }

    //  Add Movie
    @PostMapping("/movies")
    public Movie addMovie(@RequestBody Movie movie) {
        return movieRepository.save(movie);
    }

    //  Add Show
    @PostMapping("/shows")
    public Show addShow(@RequestBody Show show) {
        return showRepository.save(show);
    }

    //  View All Movies
    @GetMapping("/movies")
    public List<Movie> getAllMovies() {
        return movieRepository.findAll();
    }

    //  View All Shows
    @GetMapping("/shows")
    public List<Show> getAllShows() {
        return showRepository.findAll();
    }

    //  Delete Movie
    @DeleteMapping("/movies/{id}")
    public String deleteMovie(@PathVariable Long id) {
        movieRepository.deleteById(id);
        return "Movie deleted!";
    }
}
