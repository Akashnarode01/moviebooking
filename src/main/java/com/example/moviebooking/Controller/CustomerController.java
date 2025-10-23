package com.example.moviebooking.Controller;

import java.util.List;
import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.moviebooking.Repository.MovieRepository;
import com.example.moviebooking.Service.BookingService;
import com.example.moviebooking.entity.Booking;
import com.example.moviebooking.entity.Movie;

@RestController
@RequestMapping("/api/customer")
public class CustomerController {

    private final BookingService bookingService;
    private final MovieRepository movieRepository;

    public CustomerController(BookingService bookingService, MovieRepository movieRepository) {
        this.bookingService = bookingService;
        this.movieRepository = movieRepository;
    }

    // ✅ Search Movies
    @GetMapping("/movies")
    public List<Movie> searchMovies(@RequestParam(required = false) String title) {
        if (title == null || title.isEmpty()) {
            return movieRepository.findAll();
        }
        return movieRepository.findAll().stream()
                .filter(m -> m.getTitle().toLowerCase().contains(title.toLowerCase()))
                .toList();
    }

    //  Book Seats
    @PostMapping("/book")
    public Booking bookSeats(@RequestBody Map<String, Object> req) {
        Long userId = Long.valueOf(req.get("userId").toString());
        Long showId = Long.valueOf(req.get("showId").toString());
        List<String> seats = (List<String>) req.get("seats");
        String promo = req.containsKey("promo") ? req.get("promo").toString() : null;
        return bookingService.bookSeats(userId, showId, seats, promo);
    }

    //  View User Bookings
    @GetMapping("/bookings/{userId}")
    public List<Booking> getUserBookings(@PathVariable Long userId) {
        return bookingService.getUserBookings(userId);
    }
}