package com.example.moviebooking.Repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.moviebooking.entity.ShowSeat;

import jakarta.persistence.LockModeType;

public interface ShowSeatRepository extends JpaRepository<ShowSeat, Long> {

	Optional<ShowSeat> findByShowIdAndSeatNumber(Long showId, String seatNumber);
	
	@Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM ShowSeat s WHERE s.show.id = :showId AND s.seatNumber IN :seatNumbers")

	List<ShowSeat> findSeatsForUpdate(@Param("showId") Long showId, 
			@Param("seatNumbers") List<String> seatNumber);
	 
	List<ShowSeat> findByShowId(Long showId);

	List<ShowSeat> findByShowIdAndSeatNumberInForUpdate(Long showId, List<String> seatNumbers);
	
}
