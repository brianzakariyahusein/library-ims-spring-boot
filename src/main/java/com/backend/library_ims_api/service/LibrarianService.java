package com.backend.library_ims_api.service;

import com.backend.library_ims_api.dto.LibrarianCreateRequest;
import com.backend.library_ims_api.dto.LibrarianResponse;
import com.backend.library_ims_api.dto.LibrarianUpdateRequest;
import com.backend.library_ims_api.entity.Librarian;
import com.backend.library_ims_api.exception.ConflictException;
import com.backend.library_ims_api.exception.ResourceNotFoundException;
import com.backend.library_ims_api.repository.LibrarianRepository;
import com.backend.library_ims_api.repository.LoanRepository;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
public class LibrarianService {

    private final LibrarianRepository librarianRepository;
    private final LoanRepository loanRepository;
    private final PasswordEncoder passwordEncoder;

    public LibrarianService(LibrarianRepository librarianRepository,
                            LoanRepository loanRepository,
                            PasswordEncoder passwordEncoder) {
        this.librarianRepository = librarianRepository;
        this.loanRepository = loanRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public LibrarianResponse create(LibrarianCreateRequest request) {
        String email = normalizeEmail(request.email());

        if (librarianRepository.existsByEmail(email)) {
            throw new ConflictException("Librarian dengan email " + email + " sudah terdaftar");
        }

        Librarian librarian = new Librarian();
        librarian.setLibrarianName(request.librarianName().trim());
        librarian.setEmail(email);
        librarian.setPassword(passwordEncoder.encode(request.password()));

        return toResponse(librarianRepository.save(librarian));
    }

    @Transactional(readOnly = true)
    public List<LibrarianResponse> findAll() {
        return librarianRepository.findAll(Sort.by(Sort.Direction.ASC, "librarianId"))
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public LibrarianResponse findById(Long librarianId) {
        return toResponse(getLibrarian(librarianId));
    }

    @Transactional
    public LibrarianResponse update(Long librarianId, LibrarianUpdateRequest request) {
        Librarian librarian = getLibrarian(librarianId);
        String email = normalizeEmail(request.email());

        librarianRepository.findByEmail(email)
                .filter(existing -> !existing.getLibrarianId().equals(librarianId))
                .ifPresent(existing -> {
                    throw new ConflictException("Librarian dengan email " + email + " sudah terdaftar");
                });

        librarian.setLibrarianName(request.librarianName().trim());
        librarian.setEmail(email);

        if (request.password() != null) {
            librarian.setPassword(passwordEncoder.encode(request.password()));
        }

        return toResponse(librarianRepository.save(librarian));
    }

    @Transactional
    public void delete(Long librarianId, Long currentLibrarianId) {
        Librarian librarian = getLibrarian(librarianId);

        if (librarian.getLibrarianId().equals(currentLibrarianId)) {
            throw new ConflictException("Tidak dapat menghapus akun librarian yang sedang digunakan");
        }

        if (loanRepository.existsByLibrarian_LibrarianId(librarianId)) {
            throw new ConflictException("Librarian tidak dapat dihapus karena memiliki riwayat peminjaman");
        }

        if (librarianRepository.count() <= 1) {
            throw new ConflictException("Minimal harus ada satu librarian dalam sistem");
        }

        librarianRepository.delete(librarian);
    }

    private Librarian getLibrarian(Long librarianId) {
        return librarianRepository.findById(librarianId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Librarian tidak ditemukan dengan id: " + librarianId));
    }

    private LibrarianResponse toResponse(Librarian librarian) {
        return new LibrarianResponse(
                librarian.getLibrarianId(),
                librarian.getLibrarianName(),
                librarian.getEmail()
        );
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
