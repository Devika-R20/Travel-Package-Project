package com.example.travel.controller;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.travel.dto.ListQuery;
import com.example.travel.dto.PackageResponse;
import com.example.travel.dto.PageResponse;
import com.example.travel.service.PackageService;
import com.example.travel.service.PackageValidator;

@RestController
@RequestMapping("/api/packages")
public class PackageController {

    private final PackageService service;
    private final PackageValidator validator;

    public PackageController(PackageService service, PackageValidator validator) {
        this.service = service;
        this.validator = validator;
    }

    @PostMapping
    public ResponseEntity<PackageResponse> create(@RequestBody(required = false) String raw) {
        return ResponseEntity.status(201).body(service.create(validator.parse(raw, true)));
    }

    @GetMapping
    public PageResponse<PackageResponse> list(@RequestParam Map<String, String> params) {
        return service.list(ListQuery.from(params));
    }

    @GetMapping("/{id}")
    public PackageResponse getOne(@PathVariable String id) {
        return service.get(id);
    }

    @PutMapping("/{id}")
    public PackageResponse replace(@PathVariable String id, @RequestBody(required = false) String raw) {
        service.requireExists(id); // unknown id -> 404 before body validation
        return service.replace(id, validator.parse(raw, true));
    }

    @PatchMapping("/{id}")
    public PackageResponse update(@PathVariable String id, @RequestBody(required = false) String raw) {
        service.requireExists(id);
        return service.patch(id, validator.parse(raw, false));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
