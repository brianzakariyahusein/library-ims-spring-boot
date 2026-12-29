package com.backend.library_ims_api.repository;

import com.backend.library_ims_api.entity.Book;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface BookRepository extends JpaRepository<Book, Long> {

    Optional<Book> findByIsbn(String isbn);

    boolean existsByIsbn(String isbn);

    boolean existsByCategory_CategoryId(Long categoryId);
}
