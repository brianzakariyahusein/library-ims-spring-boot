package com.backend.library_ims_api.service;

import com.backend.library_ims_api.dto.CategoryRequest;
import com.backend.library_ims_api.dto.CategoryResponse;
import com.backend.library_ims_api.entity.Category;
import com.backend.library_ims_api.exception.ConflictException;
import com.backend.library_ims_api.exception.ResourceNotFoundException;
import com.backend.library_ims_api.repository.BookRepository;
import com.backend.library_ims_api.repository.CategoryRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final BookRepository bookRepository;

    public CategoryService(CategoryRepository categoryRepository, BookRepository bookRepository) {
        this.categoryRepository = categoryRepository;
        this.bookRepository = bookRepository;
    }

    @Transactional
    public CategoryResponse create(CategoryRequest request) {
        Category category = new Category();
        category.setCategoryName(request.categoryName().trim());
        category.setDescription(normalizeNullable(request.description()));

        Category saved = categoryRepository.save(category);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<CategoryResponse> findAll() {
        return categoryRepository.findAll(Sort.by(Sort.Direction.ASC, "categoryId"))
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public CategoryResponse findById(Long categoryId) {
        return toResponse(getCategory(categoryId));
    }

    @Transactional
    public CategoryResponse update(Long categoryId, CategoryRequest request) {
        Category category = getCategory(categoryId);
        category.setCategoryName(request.categoryName().trim());
        category.setDescription(normalizeNullable(request.description()));

        return toResponse(categoryRepository.save(category));
    }

    @Transactional
    public void delete(Long categoryId) {
        Category category = getCategory(categoryId);

        if (bookRepository.existsByCategory_CategoryId(categoryId)) {
            throw new ConflictException("Kategori tidak dapat dihapus karena masih digunakan oleh buku");
        }

        categoryRepository.delete(category);
    }

    private Category getCategory(Long categoryId) {
        return categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Kategori tidak ditemukan dengan id: " + categoryId));
    }

    private CategoryResponse toResponse(Category category) {
        return new CategoryResponse(
                category.getCategoryId(),
                category.getCategoryName(),
                category.getDescription()
        );
    }

    private String normalizeNullable(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
