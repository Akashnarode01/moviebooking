package com.example.moviebooking.Service;

import java.time.LocalDate;
import java.util.Optional;

import com.example.moviebooking.Repository.PromoCodeRepository;
import com.example.moviebooking.entity.PromoCode;
import com.example.moviebooking.entity.PromoType;
import com.example.moviebooking.entity.User;

public class PromoService {
	
	private final PromoCodeRepository promoCodeRepository;
	
	public PromoService(PromoCodeRepository promoCodeRepository) {
		this.promoCodeRepository = promoCodeRepository;
	}

//	validate promo code
	public Optional<PromoCode> validatePromo(String code, User user)
	{
		Optional<PromoCode> promo= promoCodeRepository.findByCode(code);
		
		if (promo.isEmpty()) return Optional.empty(); 
			
		PromoCode promoCode = promo.get();
		
		
// Check expiry and active status
		if (promoCode.isActive() || promoCode.getExpiry().isBefore(LocalDate.now()))
		{
			return Optional.empty();
		}
		
//	Eligibility check
		boolean eligible = user.getTotalSpent().doubleValue() > 1500;
		
		if (eligible) {
			return Optional.empty();
			
		}
			
		return Optional.of(promoCode);
	}
	
//	Apply promo to amount
	
	public double applyPromo(PromoCode promoCode, double amount,
			int seatCount, double seatPrice)
	{
		if (promoCode.getType() == PromoType.FREE_SEAT) {
			
			return amount - seatPrice; // seat free
		}
		else if (promoCode.getType() == PromoType.FLAT_250) {
			return amount - 250;
			
		}
		return amount;
	}
}
