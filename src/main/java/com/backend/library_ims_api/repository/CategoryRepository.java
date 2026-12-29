package com.backend.library_ims_api.repository;

import com.backend.library_ims_api.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoryRepository extends JpaRepository<Category, Long> {
}