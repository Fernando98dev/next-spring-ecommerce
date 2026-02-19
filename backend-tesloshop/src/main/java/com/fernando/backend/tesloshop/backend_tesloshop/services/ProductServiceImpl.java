package com.fernando.backend.tesloshop.backend_tesloshop.services;

import java.util.ArrayList;
import java.util.Comparator;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.fernando.backend.tesloshop.backend_tesloshop.models.dto.ProductDto;
import com.fernando.backend.tesloshop.backend_tesloshop.models.dto.UpdateProductRequest;
import com.fernando.backend.tesloshop.backend_tesloshop.models.dto.mapper.DtoMapperProduct;
import com.fernando.backend.tesloshop.backend_tesloshop.models.entities.Category;
import com.fernando.backend.tesloshop.backend_tesloshop.models.entities.Gender;
import com.fernando.backend.tesloshop.backend_tesloshop.models.entities.Product;
import com.fernando.backend.tesloshop.backend_tesloshop.models.entities.ProductImage;
import com.fernando.backend.tesloshop.backend_tesloshop.models.entities.Size;
import com.fernando.backend.tesloshop.backend_tesloshop.models.request.ProductRequest;
import com.fernando.backend.tesloshop.backend_tesloshop.repositories.CategoryRepositorie;
import com.fernando.backend.tesloshop.backend_tesloshop.repositories.ProductRepositorie;

@Service
public class ProductServiceImpl implements ProductService {

    @Autowired
    private ProductRepositorie repository;

    @Autowired
    private CategoryRepositorie categoryRepository;

    @Override
    public Page<Product> findAll(String gender, Pageable pageable) {

        if (gender == null || gender.isBlank()) {
            return repository.findAll(pageable);
        }

        Gender g;
        try {
            g = Gender.valueOf(gender.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new RuntimeException(
                    "Gender inválido: " + gender + ". Usa: men|women|kid|unisex");
        }

        return repository.findByGender(g, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ProductDto> findById(Long id) {
        return repository.findById(id)
                .map(this::mapToDto);
    }

    @Override
    @Transactional
    public ProductDto save(Product product) {
        return null;
    }

    @Override
    public void remove(Long id) {
        repository.deleteById(id);
    }

    @Override
    public Optional<ProductDto> update(ProductRequest product, Long id) {

        Optional<Product> o = repository.findById(id);
        Product productOptional = null;
        if (o.isPresent()) {
            Product productDb = o.orElseThrow();
            productDb.setSlug(product.getSlug());
            productOptional = repository.save(productDb);
        }
        return Optional.ofNullable(DtoMapperProduct.builder().setProduct(productOptional).build());

    }

    @Override
    public Optional<Product> findBySlug(String slug) {
        // TODO Auto-generated method stub
        return repository.findBySlug(slug);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProductDto> findAllDto(Gender gender, Pageable pageable) {

        Page<Product> page;

        if (gender == null) {
            page = repository.findAll(pageable);
        } else {
            page = repository.findByGender(gender, pageable);
        }

        return page.map(this::mapToDto);
    }

    private ProductDto mapToDto(Product product) {

        ProductDto dto = new ProductDto();

        dto.setId(product.getId());
        dto.setTitle(product.getTitle());
        dto.setSlug(product.getSlug());
        dto.setPrice(product.getPrice());
        dto.setDescription(product.getDescription());
        dto.setInStock(product.getInStock());
        dto.setGender(product.getGender());
        dto.setCategory(
                product.getCategory() != null
                        ? product.getCategory().getName()
                        : null);

        // ✅ SIZES (Entity → DTO)
        dto.setSizes(
                product.getSizes() == null
                        ? List.of()
                        : product.getSizes()
                                .stream()
                                .map(Size::name)
                                .toList());

        // ✅ TAGS (si es ElementCollection<String>)
        dto.setTags(
                product.getTags() == null
                        ? List.of()
                        : new ArrayList<>(product.getTags()));

        dto.setProductImages(
                product.getProductImages().stream()
                        .sorted(Comparator.comparingInt(ProductImage::getPosition))
                        .map(ProductImage::getUrl)
                        .toList());

        return dto;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ProductDto> findBySlugDto(String slug) {
        return repository.findBySlug(slug)
                .map(this::mapToDto);
    }

    @Override
    @Transactional
    public Object updateProduct(Long id, UpdateProductRequest request) {

        Product product = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found"));

        // Buscar category
        Category category = categoryRepository.findById(request.categoryId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Category not found"));

        product.setTitle(request.title());
        product.setSlug(request.slug());
        product.setDescription(request.description());
        product.setPrice(request.price());
        product.setInStock(request.inStock());
        product.setCategory(category);

        // Si sizes en tu entity es List<String>
        product.setSizes(request.sizes());

        product.setTags(request.tags());
        product.setGender(request.gender());

        Product saved = repository.save(product);

        return saved; // o un DTO si quieres
    }

}
