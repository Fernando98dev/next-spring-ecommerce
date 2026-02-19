package com.fernando.backend.tesloshop.backend_tesloshop.models.dto;

import java.util.List;

import com.fernando.backend.tesloshop.backend_tesloshop.models.entities.Category;
import com.fernando.backend.tesloshop.backend_tesloshop.models.entities.Gender;
import com.fernando.backend.tesloshop.backend_tesloshop.models.entities.Size;

public class ProductDto {

    private Long id;
    private String title;
    private String description;
    private long inStock;
    private double price;
    private List<String> sizes;
    private String slug;
    private String category; // 👈 SOLO EL NAME

    public ProductDto() {
    }

    public ProductDto(Long id, String title, String description, long inStock, double price,
            String slug) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.inStock = inStock;
        this.price = price;
        this.slug = slug;
    }

    private List<String> tags;
    private Gender gender;

    private List<String> productImages;

    public ProductDto(Long id, String title, String description, long inStock, double price, List<String> sizes,
            String slug, Gender gender, String category) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.inStock = inStock;
        this.price = price;
        this.sizes = sizes;
        this.slug = slug;
        this.gender = gender;
        this.category = category;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public long getInStock() {
        return inStock;
    }

    public void setInStock(long inStock) {
        this.inStock = inStock;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public List<String> getSizes() {
        return sizes;
    }

    public void setSizes(List<String> sizes) {
        this.sizes = sizes;
    }

    public String getSlug() {
        return slug;
    }

    public void setSlug(String slug) {
        this.slug = slug;
    }

    public List<String> getTags() {
        return tags;
    }

    public void setTags(List<String> tags) {
        this.tags = tags;
    }

    public Gender getGender() {
        return gender;
    }

    public void setGender(Gender gender) {
        this.gender = gender;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public List<String> getProductImages() {
        return productImages;
    }

    public void setProductImages(List<String> productImages) {
        this.productImages = productImages;
    }
}
