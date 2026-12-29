package com.backend.library_ims_api.repository;

import com.backend.library_ims_api.entity.Librarian;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface LibrarianRepository extends JpaRepository<Librarian, Long> {
    Optional<Librarian> findByEmail(String email);
    boolean existsByEmail(String email);
}