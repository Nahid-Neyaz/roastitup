package com.roastitup.backend.repositories;


import com.roastitup.backend.models.Roast;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RoastRepository extends JpaRepository<Roast, String> {
    // Just by extending JpaRepository, Spring Boot automatically writes the SQL
    // for save(), findById(), delete(), and findAll() behind the scenes!
}