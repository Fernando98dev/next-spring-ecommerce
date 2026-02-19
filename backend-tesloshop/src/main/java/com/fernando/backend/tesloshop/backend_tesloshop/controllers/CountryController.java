package com.fernando.backend.tesloshop.backend_tesloshop.controllers;

import java.util.List;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.fernando.backend.tesloshop.backend_tesloshop.models.entities.Country;
import com.fernando.backend.tesloshop.backend_tesloshop.services.CountryService;

@RestController
@RequestMapping("/api/countries")
@CrossOrigin(origins = "*")
public class CountryController {

    private final CountryService service;

    public CountryController(CountryService service) {
        this.service = service;
    }

    // 👉 Obtener todos los países
    @GetMapping
    public List<com.fernando.backend.tesloshop.backend_tesloshop.models.entities.Country> getAllCountries() {
        return service.findAll();
    }

    // 👉 Obtener país por ID (String)
    @GetMapping("/{id}")
    public Country getCountryById(@PathVariable String id) {
        return service.findById(id);
    }
}
