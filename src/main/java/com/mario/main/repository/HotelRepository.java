package com.mario.main.repository;

import com.mario.main.model.Hotel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface HotelRepository extends JpaRepository<Hotel, Long> {
    
    // Find hotels linked to a specific destination ID
    List<Hotel> findByDestinationId(Long destinationId);
    
}