package com.fernando.backend.tesloshop.backend_tesloshop.repositories;

import org.springframework.data.jpa.repository.JpaRepository;

import com.fernando.backend.tesloshop.backend_tesloshop.models.entities.Country;

public interface CountryRepositorie extends JpaRepository<Country, String> {
}
