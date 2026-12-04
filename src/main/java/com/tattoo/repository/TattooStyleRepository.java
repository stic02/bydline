package com.tattoo.repository;

import com.tattoo.model.TattooStyle;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TattooStyleRepository extends JpaRepository<TattooStyle, Long> {
}