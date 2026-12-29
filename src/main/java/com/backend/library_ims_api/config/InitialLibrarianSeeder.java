package com.backend.library_ims_api.config;

import com.backend.library_ims_api.entity.Librarian;
import com.backend.library_ims_api.repository.LibrarianRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Locale;

@Component
public class InitialLibrarianSeeder implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(InitialLibrarianSeeder.class);

    private final LibrarianRepository librarianRepository;
    private final PasswordEncoder passwordEncoder;
    private final String name;
    private final String email;
    private final String password;

    public InitialLibrarianSeeder(LibrarianRepository librarianRepository,
                                  PasswordEncoder passwordEncoder,
                                  @Value("${app.seed.librarian.name}") String name,
                                  @Value("${app.seed.librarian.email}") String email,
                                  @Value("${app.seed.librarian.password}") String password) {
        this.librarianRepository = librarianRepository;
        this.passwordEncoder = passwordEncoder;
        this.name = name;
        this.email = email;
        this.password = password;
    }

    @Override
    public void run(ApplicationArguments args) {
        String normalizedEmail = email == null ? "" : email.trim().toLowerCase(Locale.ROOT);

        if (normalizedEmail.isEmpty() || password == null || password.isBlank()) {
            log.warn("Initial librarian seeding skipped: set INITIAL_LIBRARIAN_EMAIL and "
                    + "INITIAL_LIBRARIAN_PASSWORD to enable it.");
            return;
        }

        if (password.length() < 8) {
            throw new IllegalStateException("INITIAL_LIBRARIAN_PASSWORD minimal 8 karakter.");
        }

        if (librarianRepository.existsByEmail(normalizedEmail)) {
            log.info("Initial librarian seeding skipped: librarian with email {} already exists.", normalizedEmail);
            return;
        }

        Librarian librarian = new Librarian();
        librarian.setLibrarianName(name == null || name.isBlank() ? "Library Administrator" : name.trim());
        librarian.setEmail(normalizedEmail);
        librarian.setPassword(passwordEncoder.encode(password));
        librarianRepository.save(librarian);

        log.info("Initial librarian created with email {}.", normalizedEmail);
    }
}
