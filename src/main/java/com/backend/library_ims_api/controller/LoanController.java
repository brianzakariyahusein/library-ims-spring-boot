package com.backend.library_ims_api.controller;

import com.backend.library_ims_api.dto.LoanRequest;
import com.backend.library_ims_api.dto.LoanResponse;
import com.backend.library_ims_api.service.LoanService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/loans")
public class LoanController {

    private final LoanService loanService;

    public LoanController(LoanService loanService) {
        this.loanService = loanService;
    }

    @PostMapping
    public ResponseEntity<LoanResponse> create(@Valid @RequestBody LoanRequest request,
                                               @AuthenticationPrincipal Jwt jwt) {
        Long librarianId = ((Number) jwt.getClaim("librarianId")).longValue();
        return ResponseEntity.status(HttpStatus.CREATED).body(loanService.create(request, librarianId));
    }

    @GetMapping
    public ResponseEntity<List<LoanResponse>> findAll() {
        return ResponseEntity.ok(loanService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<LoanResponse> findById(@PathVariable Long id) {
        return ResponseEntity.ok(loanService.findById(id));
    }

    @GetMapping("/member/{memberId}")
    public ResponseEntity<List<LoanResponse>> findByMember(@PathVariable Long memberId) {
        return ResponseEntity.ok(loanService.findByMemberId(memberId));
    }
}
