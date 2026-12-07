package com.sravantipallela.claims.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.sravantipallela.claims.dto.ClaimResponse;
import com.sravantipallela.claims.dto.PageResponse;
import com.sravantipallela.claims.entity.ClaimStatus;
import com.sravantipallela.claims.exception.ClaimNotFoundException;
import com.sravantipallela.claims.service.ClaimService;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(ClaimController.class)
class ClaimControllerTest {

    private static final String VALID_BODY = """
            {
              "policyNumber": "POL-1001",
              "claimantName": "Jane Doe",
              "claimantEmail": "jane.doe@example.com",
              "incidentDate": "2026-11-01",
              "incidentDescription": "Hail damage to roof.",
              "claimedAmount": 2500.00
            }
            """;

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private ClaimService claimService;

    @Test
    void registerReturns201WithLocationAndBody() throws Exception {
        when(claimService.register(any())).thenReturn(sampleClaim(7L));

        mvc.perform(post("/api/claims").contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "http://localhost/api/claims/7"))
                .andExpect(jsonPath("$.claimNumber").value("CLM-000007"))
                .andExpect(jsonPath("$.status").value("FNOL"))
                .andExpect(jsonPath("$.incidentDate").value("2026-11-01"));
    }

    @Test
    void registerRejectsInvalidFieldsWith400AndFieldErrors() throws Exception {
        String body = """
                {
                  "policyNumber": " ",
                  "claimantName": "Jane Doe",
                  "claimantEmail": "not-an-email",
                  "incidentDate": "2999-01-01",
                  "incidentDescription": "Hail damage to roof.",
                  "claimedAmount": -5
                }
                """;

        mvc.perform(post("/api/claims").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Validation failed"))
                .andExpect(jsonPath("$.errors.policyNumber").exists())
                .andExpect(jsonPath("$.errors.claimantEmail").exists())
                .andExpect(jsonPath("$.errors.incidentDate").exists())
                .andExpect(jsonPath("$.errors.claimedAmount").exists());

        verifyNoInteractions(claimService);
    }

    @Test
    void registerRejectsMalformedJsonWith400() throws Exception {
        mvc.perform(post("/api/claims").contentType(MediaType.APPLICATION_JSON).content("{not json"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Malformed request"));
    }

    @Test
    void getReturns404ProblemWhenClaimMissing() throws Exception {
        when(claimService.getById(99L)).thenThrow(new ClaimNotFoundException(99L));

        mvc.perform(get("/api/claims/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.detail").value("Claim 99 not found"));
    }

    @Test
    void listPassesFiltersAndDefaultsToNewestFirst() throws Exception {
        when(claimService.list(any(), any(), any(), any()))
                .thenReturn(new PageResponse<>(List.of(sampleClaim(1L)), 0, 20, 1, 1));

        mvc.perform(get("/api/claims").param("status", "FNOL").param("adjuster", "adjuster.alex"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].claimNumber").value("CLM-000001"))
                .andExpect(jsonPath("$.totalElements").value(1));

        ArgumentCaptor<Pageable> pageable = ArgumentCaptor.forClass(Pageable.class);
        verify(claimService).list(eq(ClaimStatus.FNOL), eq("adjuster.alex"), eq(null), pageable.capture());
        org.assertj.core.api.Assertions.assertThat(pageable.getValue().getPageSize()).isEqualTo(20);
        org.assertj.core.api.Assertions.assertThat(pageable.getValue().getSort())
                .isEqualTo(Sort.by(Sort.Direction.DESC, "createdAt"));
    }

    @Test
    void listRejectsUnknownStatusWith400() throws Exception {
        mvc.perform(get("/api/claims").param("status", "LOST"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Invalid parameter"));
    }

    private static ClaimResponse sampleClaim(long id) {
        Instant now = Instant.parse("2026-12-01T10:00:00Z");
        return new ClaimResponse(id, "CLM-%06d".formatted(id), "POL-1001", "Jane Doe", "jane.doe@example.com",
                null, LocalDate.of(2026, 11, 1), "Hail damage to roof.", new BigDecimal("2500.00"),
                null, null, ClaimStatus.FNOL, null, now, now);
    }
}
