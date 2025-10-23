package com.example.moviebooking.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import com.example.moviebooking.Repository.BookingRepository;
import com.example.moviebooking.Repository.ShowRepository;
import com.example.moviebooking.Repository.ShowSeatRepository;
import com.example.moviebooking.Repository.UserRepository;
import com.example.moviebooking.entity.Booking;
import com.example.moviebooking.entity.PromoCode;
import com.example.moviebooking.entity.Show;
import com.example.moviebooking.entity.ShowSeat;
import com.example.moviebooking.entity.User;

import jakarta.transaction.Transactional;

public class BookingService {

	private final BookingRepository bookingRepository;
	private final ShowSeatRepository showSeatRepository;
	private final ShowRepository showRepository;
	private final UserRepository userRepository;
	private final PromoService promoService;

	public BookingService(BookingRepository bookingRepository, ShowSeatRepository showSeatRepository,
			ShowRepository showRepository, UserRepository userRepository, PromoService promoService) {

		this.bookingRepository = bookingRepository;
		this.showSeatRepository = showSeatRepository;
		this.showRepository = showRepository;
		this.userRepository = userRepository;
		this.promoService = promoService;
	}

	@Transactional
	public Booking bookSeats(Long userId, Long showId, List<String> seatNumbers, String promoCode) {
		User user = userRepository.findById(userId).orElseThrow(() -> new RuntimeException("User not found"));
		Show show = showRepository.findById(showId).orElseThrow(() -> new RuntimeException(" Show not found"));

//    	Lock seats (pessimistic lock to prevent duplicate booking)

		/*
		 * List<ShowSeat> seats = showSeatRepository. findBy(showId, seatNumbers);
		 */
		List<ShowSeat> seats = showSeatRepository.findByShowIdAndSeatNumberInForUpdate(showId, seatNumbers);

//    	Check if already booked
		for (ShowSeat seat : seats) {
			if (seat.isBooked()) {
				throw new RuntimeException("One or more seats are already booked!");

			}
		}

//    	Calculate total amount
		double total = show.getPricePerSeat().doubleValue() * seatNumbers.size();

//    	Apply promo (if any)
		String appliedPromo = null;
		if (promoCode != null && !promoCode.isEmpty()) {

			Optional<PromoCode> promo = promoService.validatePromo(promoCode, user);
			if (promo.isPresent()) {
				total = promoService.applyPromo(promo.get(), total, seatNumbers.size(),
						show.getPricePerSeat().doubleValue());
				appliedPromo = promo.get().getCode();

			} else {
				throw new RuntimeException("Invalid or ineligible promo code");
			}
		}
		
//		Mark seats as booked
		
		for (ShowSeat seat : seats) {
            seat.setBooked(true);
            showSeatRepository.save(seat);
        }
		
//		Create booking record
		
		Booking booking = new Booking();
        booking.setUser(user);
        booking.setShow(show);
        booking.setSeats(seatNumbers);
        booking.setAmountPaid(BigDecimal.valueOf(total));
        booking.setBookedAt(LocalDateTime.now());
        booking.setPromoApplication(appliedPromo);

        bookingRepository.save(booking);
        
//      Update user total spent
        user.setTotalSpent(user.getTotalSpent().add(BigDecimal.valueOf(total)));
        userRepository.save(user);
        
        return booking;

	}
	
	public List<Booking> getUserBookings(Long userId)
	{
		return bookingRepository.findByUserId(userId);
	}

}
