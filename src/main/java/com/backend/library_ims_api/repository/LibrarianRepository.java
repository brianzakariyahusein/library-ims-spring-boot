package com.backend.library_ims_api.repository;

import com.backend.library_ims_api.entity.Librarian;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LibrarianRepository extends JpaRepository<Librarian, Long> {
}