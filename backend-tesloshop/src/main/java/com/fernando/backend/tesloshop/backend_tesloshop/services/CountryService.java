package com.fernando.backend.tesloshop.backend_tesloshop.services;

import java.util.List;

import org.springframework.stereotype.Service;

import com.fernando.backend.tesloshop.backend_tesloshop.models.entities.Country;
import com.fernando.backend.tesloshop.backend_tesloshop.repositories.CountryRepositorie;

@Service
public class CountryService {

    private final CountryRepositorie repository;

    public CountryService(CountryRepositorie repository) {
        this.repository = repository;
    }

    public List<com.fernando.backend.tesloshop.backend_tesloshop.models.entities.Country> findAll() {
        return repository.findAll();
    }

    public Country findById(String id) {
        return repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Country not found"));
    }
}
