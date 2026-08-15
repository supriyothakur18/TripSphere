package com.mario.main.repository;

import com.mario.main.model.Destination;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ClientDestinationRepository extends JpaRepository<Destination, Long> {

    List<Destination> findByNameContainingIgnoreCase(String name);

    List<Destination> findByCategoryIgnoreCase(String category);

    List<Destination> findByNameContainingIgnoreCaseAndCategoryIgnoreCase(String name, String category);
}