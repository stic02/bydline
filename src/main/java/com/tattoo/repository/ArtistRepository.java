package com.tattoo.repository;

import com.tattoo.model.Artist;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ArtistRepository extends JpaRepository<Artist, Long> {
    List<Artist> findBySpecialization(String specialization);
    List<Artist> findByRatingGreaterThanEqual(Double rating);
}