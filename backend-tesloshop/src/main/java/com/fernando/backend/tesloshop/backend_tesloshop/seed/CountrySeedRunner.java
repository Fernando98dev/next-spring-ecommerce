package com.fernando.backend.tesloshop.backend_tesloshop.seed;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import com.fernando.backend.tesloshop.backend_tesloshop.models.entities.Country;
import com.fernando.backend.tesloshop.backend_tesloshop.repositories.CountryRepositorie;

import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.io.InputStream;
import java.util.List;

@Component
public class CountrySeedRunner implements CommandLineRunner {

    private final CountryRepositorie countryRepository;
    private final ObjectMapper objectMapper;

    public CountrySeedRunner(
            CountryRepositorie countryRepository,
            ObjectMapper objectMapper) {
        this.countryRepository = countryRepository;
        this.objectMapper = objectMapper;
    }

    @Override
    @Transactional
    public void run(String... args) throws Exception {

        // Evita insertar de nuevo si ya hay datos
        if (countryRepository.count() > 0)
            return;

        ClassPathResource resource = new ClassPathResource("seed/countries.json");

        try (InputStream inputStream = resource.getInputStream()) {

            List<Country> countries = objectMapper.readValue(
                    inputStream,
                    new TypeReference<List<Country>>() {
                    });

            countryRepository.saveAll(countries);
        }
    }
}
