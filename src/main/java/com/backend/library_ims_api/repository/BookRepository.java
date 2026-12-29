package com.backend.library_ims_api.repository;

import com.backend.library_ims_api.entity.Book;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BookRepository extends JpaRepository<Book, Long> {
}