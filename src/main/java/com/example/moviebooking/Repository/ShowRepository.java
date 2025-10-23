package com.example.moviebooking.Repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.moviebooking.entity.Show;

public interface ShowRepository extends JpaRepository<Show, Long> {

}
