package com.example.moviebooking.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import com.example.moviebooking.Repository.MovieRepository;
import com.example.moviebooking.Repository.ShowRepository;
import com.example.moviebooking.entity.Movie;
import com.example.moviebooking.entity.Show;

public class AdminService {
	
	private final MovieRepository movieRepository;
	
	private final ShowRepository showRepository;
	
	public AdminService(MovieRepository movieRepository, ShowRepository showRepository)
	{
		this.movieRepository = movieRepository;
		this.showRepository = showRepository;
	}
	
//	Add new movie
	
	public Movie addMovie(String title, String description)
	{
		Movie movie = new Movie();
		movie.setTitle(title);
		
		movie.setDescription(description);
		
		return movieRepository.save(movie);
	}
	
//	List all movies
	
	public List<Movie> getAllMovie()
	{
		return movieRepository.findAll();
	}
	
//	Add new show for a movie
	
	public Show addShow(Long movieId, LocalDateTime showTime, 
			BigDecimal price, int totalSeats) {
		
		Movie movie = movieRepository.findById(movieId).
				orElseThrow(() -> new RuntimeException("Movie not found"));
		
		Show show = new Show();
		
		show.setMovie(movie);
		show.setShowTime(showTime);
		show.setPricePerSeat(price);
		show.setTotalSeats(totalSeats);
		 return showRepository.save(show);
		
	}
	
//	List all shows
	
	public List<Show> getAllShows()
	{
		return showRepository.findAll();
	}

//	Delete movie
	
	public void deleteMovie(Long id) 
	{
		movieRepository.deleteById(id);
	}
	
//	Delete show
	
	public void deleteShow(Long id)
	{
		showRepository.deleteById(id);
	}
	
	
}
