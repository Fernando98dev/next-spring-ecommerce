package com.fernando.backend.tesloshop.backend_tesloshop.seed;

import com.fernando.backend.tesloshop.backend_tesloshop.models.dto.ProductSeedDto;
import com.fernando.backend.tesloshop.backend_tesloshop.models.entities.Category;
import com.fernando.backend.tesloshop.backend_tesloshop.models.entities.Gender;
import com.fernando.backend.tesloshop.backend_tesloshop.models.entities.Product;
import com.fernando.backend.tesloshop.backend_tesloshop.models.entities.ProductImage;
import com.fernando.backend.tesloshop.backend_tesloshop.models.entities.Size;
import com.fernando.backend.tesloshop.backend_tesloshop.repositories.CategoryRepositorie;
import com.fernando.backend.tesloshop.backend_tesloshop.repositories.ProductRepositorie;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.io.InputStream;
import java.util.*;
import java.util.stream.Collectors;

@Component
public class ProductSeedRunner implements CommandLineRunner {

    private final ObjectMapper mapper;
    private final ProductRepositorie productRepository;
    private final CategoryRepositorie categoryRepository;

    public ProductSeedRunner(
            ObjectMapper mapper,
            ProductRepositorie productRepository,
            CategoryRepositorie categoryRepository) {
        this.mapper = mapper;
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
    }

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        loadProducts();
    }

    private void loadProducts() {
        try (InputStream is = getClass().getResourceAsStream("/seed/products.json")) {

            if (is == null) {
                throw new RuntimeException("No encuentro /seed/products.json en resources");
            }

            List<ProductSeedDto> seed = Arrays.asList(mapper.readValue(is, ProductSeedDto[].class));

            // 1) Categorías únicas
            Map<String, Category> categories = new HashMap<>();

            for (ProductSeedDto dto : seed) {
                String name = dto.getCategory().trim().toLowerCase();

                categories.computeIfAbsent(name, key -> categoryRepository.findByNameIgnoreCase(key)
                        .orElseGet(() -> categoryRepository.save(new Category(key))));
            }

            // 2) Insert/Update productos por slug
            for (ProductSeedDto dto : seed) {

                String slug = dto.getSlug().trim();

                Product p = productRepository.findBySlug(slug).orElseGet(Product::new);

                // Set fields
                p.setTitle(dto.getTitle());
                p.setDescription(dto.getDescription());
                p.setPrice(dto.getPrice());
                p.setInStock(dto.getInStock());
                p.setSlug(slug);

                // Gender
                p.setGender(Gender.valueOf(dto.getGender().trim().toUpperCase()));

                // Sizes
                p.setSizes(
                        dto.getSizes() != null
                                ? dto.getSizes().stream()
                                        .map(String::toUpperCase)
                                        .map(Size::valueOf)
                                        .collect(Collectors.toSet())
                                : new HashSet<>());

                // Tags
                p.setTags(dto.getTags() != null ? new HashSet<>(dto.getTags()) : new HashSet<>());

                // Category
                Category category = categories.get(dto.getCategory().trim().toLowerCase());
                p.setCategory(category);

                // Images (reemplazar)
                List<ProductImage> images = new ArrayList<>();

                if (dto.getImages() != null) {
                    int position = 0;
                    for (String img : dto.getImages()) {
                        ProductImage pi = new ProductImage();
                        pi.setUrl(img);
                        pi.setPosition(position++);
                        pi.setProduct(p);
                        images.add(pi);
                    }
                }

                p.getProductImages().clear(); // IMPORTANTE
                p.getProductImages().addAll(images);

                productRepository.save(p);
            }

        } catch (Exception e) {
            throw new RuntimeException("Error cargando seed de productos", e);
        }
    }

}
