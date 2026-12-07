package com.sravantipallela.claims.controller;

import com.sravantipallela.claims.dto.ClaimDetailResponse;
import com.sravantipallela.claims.dto.ClaimResponse;
import com.sravantipallela.claims.dto.CreateClaimRequest;
import com.sravantipallela.claims.dto.PageResponse;
import com.sravantipallela.claims.entity.ClaimStatus;
import com.sravantipallela.claims.service.ClaimService;
import jakarta.validation.Valid;
import java.net.URI;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/claims")
public class ClaimController {

    private final ClaimService claimService;

    public ClaimController(ClaimService claimService) {
        this.claimService = claimService;
    }

    /** FR-1: register a claim (FNOL). Returns 201 with a Location header. */
    @PostMapping
    public ResponseEntity<ClaimResponse> register(@Valid @RequestBody CreateClaimRequest request) {
        ClaimResponse created = claimService.register(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    /** FR-2: one claim with payments and history. */
    @GetMapping("/{id}")
    public ClaimDetailResponse get(@PathVariable Long id) {
        return claimService.getById(id);
    }

    /** FR-2: list claims, newest first by default. Example: /api/claims?status=FNOL&page=0&size=20 */
    @GetMapping
    public PageResponse<ClaimResponse> list(
            @RequestParam(required = false) ClaimStatus status,
            @RequestParam(required = false) String adjuster,
            @RequestParam(required = false) String policyNumber,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return claimService.list(status, adjuster, policyNumber, pageable);
    }
}
