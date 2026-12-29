package com.backend.library_ims_api.controller;

import com.backend.library_ims_api.dto.LibrarianCreateRequest;
import com.backend.library_ims_api.dto.LibrarianResponse;
import com.backend.library_ims_api.dto.LibrarianUpdateRequest;
import com.backend.library_ims_api.service.LibrarianService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/librarians")
public class LibrarianController {

    private final LibrarianService librarianService;

    public LibrarianController(LibrarianService librarianService) {
        this.librarianService = librarianService;
    }

    @PostMapping
    public ResponseEntity<LibrarianResponse> create(@Valid @RequestBody LibrarianCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(librarianService.create(request));
    }

    @GetMapping
    public ResponseEntity<List<LibrarianResponse>> findAll() {
        return ResponseEntity.ok(librarianService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<LibrarianResponse> findById(@PathVariable Long id) {
        return ResponseEntity.ok(librarianService.findById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<LibrarianResponse> update(@PathVariable Long id,
                                                    @Valid @RequestBody LibrarianUpdateRequest request) {
        return ResponseEntity.ok(librarianService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id,
                                       @AuthenticationPrincipal Jwt jwt) {
        Object claim = jwt.getClaim("librarianId");
        Long currentLibrarianId = claim instanceof Number number
                ? number.longValue()
                : Long.valueOf(String.valueOf(claim));

        librarianService.delete(id, currentLibrarianId);
        return ResponseEntity.noContent().build();
    }
}
