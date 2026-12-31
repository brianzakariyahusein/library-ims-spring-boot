package com.backend.library_ims_api.controller;

import com.backend.library_ims_api.dto.ReturnRequest;
import com.backend.library_ims_api.dto.ReturnResponse;
import com.backend.library_ims_api.service.ReturnService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/returns")
public class ReturnController {

    private final ReturnService returnService;

    public ReturnController(ReturnService returnService) {
        this.returnService = returnService;
    }

    @PostMapping
    public ResponseEntity<ReturnResponse> create(@Valid @RequestBody ReturnRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(returnService.create(request));
    }

    @GetMapping
    public ResponseEntity<List<ReturnResponse>> findAll() {
        return ResponseEntity.ok(returnService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ReturnResponse> findById(@PathVariable Long id) {
        return ResponseEntity.ok(returnService.findById(id));
    }
}
