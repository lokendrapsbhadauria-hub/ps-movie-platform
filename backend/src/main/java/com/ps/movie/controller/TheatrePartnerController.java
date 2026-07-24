package com.ps.movie.controller;

import com.ps.movie.dto.ApiResponse;
import com.ps.movie.dto.TheatrePartnerRequest;
import com.ps.movie.entity.TheatrePartner;
import com.ps.movie.exception.ResourceNotFoundException;
import com.ps.movie.repository.TheatrePartnerRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/partners")
@RequiredArgsConstructor
@Tag(name = "Theatre Partners", description = "Theatre partner management endpoints")
public class TheatrePartnerController {

    private final TheatrePartnerRepository partnerRepository;
    private final PasswordEncoder passwordEncoder;

    @PostMapping("/register")
    @Operation(summary = "Register a new theatre partner")
    public ResponseEntity<ApiResponse<Map<String, Object>>> registerPartner(
            @Valid @RequestBody TheatrePartnerRequest request) {
        
        TheatrePartner partner = TheatrePartner.builder()
                .companyName(request.getCompanyName())
                .contactPerson(request.getContactPerson())
                .email(request.getEmail())
                .phone(request.getPhone())
                .businessLicense(request.getBusinessLicense())
                .gstNumber(request.getGstNumber())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .build();

        partner = partnerRepository.save(partner);

        Map<String, Object> response = new HashMap<>();
        response.put("id", partner.getId().toString());
        response.put("companyName", partner.getCompanyName());
        response.put("email", partner.getEmail());

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Partner registered successfully", response));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get partner by ID")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getPartner(@PathVariable UUID id) {
        TheatrePartner partner = partnerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Partner not found"));

        Map<String, Object> response = new HashMap<>();
        response.put("id", partner.getId().toString());
        response.put("companyName", partner.getCompanyName());
        response.put("contactPerson", partner.getContactPerson());
        response.put("email", partner.getEmail());
        response.put("phone", partner.getPhone());
        response.put("commissionRate", partner.getCommissionRate());

        return ResponseEntity.ok(ApiResponse.success(response));
    }
}
