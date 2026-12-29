package com.backend.library_ims_api.service;

import com.backend.library_ims_api.dto.LoginRequest;
import com.backend.library_ims_api.dto.LoginResponse;
import com.backend.library_ims_api.entity.Librarian;
import com.backend.library_ims_api.repository.LibrarianRepository;
import com.backend.library_ims_api.security.JwtService;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
public class AuthService {

    private static final String INVALID_CREDENTIALS_MESSAGE = "Email atau password salah";

    private final LibrarianRepository librarianRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(LibrarianRepository librarianRepository,
                       PasswordEncoder passwordEncoder,
                       JwtService jwtService) {
        this.librarianRepository = librarianRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest request) {
        String normalizedEmail = request.email().trim().toLowerCase(Locale.ROOT);

        Librarian librarian = librarianRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new BadCredentialsException(INVALID_CREDENTIALS_MESSAGE));

        if (!passwordEncoder.matches(request.password(), librarian.getPassword())) {
            throw new BadCredentialsException(INVALID_CREDENTIALS_MESSAGE);
        }

        String token = jwtService.generateToken(librarian);
        return new LoginResponse(token, "Bearer");
    }
}
