package com.assurnova.claimscenter.controller;

import com.assurnova.claimscenter.config.DecisionSecurityConfig;
import com.assurnova.claimscenter.entity.Claim;
import com.assurnova.claimscenter.enums.ClaimStatus;
import com.assurnova.claimscenter.exception.ResourceNotFoundException;
import com.assurnova.claimscenter.exception.ServiceUnavailableException;
import com.assurnova.claimscenter.service.ClaimService;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.AmqpException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import java.math.BigDecimal;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Codes HTTP et format des erreurs. */
@WebMvcTest(controllers = ClaimController.class, properties = {
        "spring.cloud.config.enabled=false", "eureka.client.enabled=false"})
@Import(DecisionSecurityConfig.class)
class ClaimControllerTest {

    private static final String VALID = """
            {"policyId":1,"customerId":4,"claimType":"AUTO","description":"Accident sur un parking",
             "claimedAmount":800,"incidentDate":"2026-01-10"}""";

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private ClaimService service;

    @Test
    void invalidFieldsReturn400WithDetails() throws Exception {
        mvc.perform(post("/api/claims").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"policyId\":1,\"claimedAmount\":-5,\"incidentDate\":\"2099-01-01\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Données invalides"))
                .andExpect(jsonPath("$.errors.customerId").exists())
                .andExpect(jsonPath("$.errors.claimedAmount").exists())
                .andExpect(jsonPath("$.errors.incidentDate").exists());
        verifyNoInteractions(service);
    }

    @Test
    void unknownTypeReturns400() throws Exception {
        mvc.perform(post("/api/claims").contentType(MediaType.APPLICATION_JSON)
                        .content(VALID.replace("AUTO", "ZZZ")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").exists());
    }

    @Test
    void policyServiceDownReturns503() throws Exception {
        when(service.createClaim(any())).thenThrow(new ServiceUnavailableException("MS2 indisponible", null));
        mvc.perform(post("/api/claims").contentType(MediaType.APPLICATION_JSON).content(VALID))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.message").value("MS2 indisponible"));
    }

    @Test
    void unknownStatusReturns400() throws Exception {
        mvc.perform(patch("/api/claims/1/status").with(manager()).param("status", "ZZZ"))
                .andExpect(status().isBadRequest());
        mvc.perform(patch("/api/claims/1/status").with(manager())).andExpect(status().isBadRequest());
    }

    @Test
    void forbiddenTransitionReturns409() throws Exception {
        when(service.updateStatus(any(), any(), any(), any())).thenThrow(new IllegalStateException("interdit"));
        mvc.perform(patch("/api/claims/1/status").with(manager()).param("status", "CLOSED"))
                .andExpect(status().isConflict());
    }

    @Test
    void rabbitDownReturns503() throws Exception {
        when(service.updateStatus(any(), any(), any(), any())).thenThrow(new AmqpException("arrêté"));
        mvc.perform(patch("/api/claims/1/status").with(manager()).param("status", "APPROVED"))
                .andExpect(status().isServiceUnavailable());
    }

    @Test
    void deleteReturns204Or404() throws Exception {
        doThrow(new ResourceNotFoundException("Sinistre introuvable : 77")).when(service).deleteClaim(77L);
        mvc.perform(delete("/api/claims/1")).andExpect(status().isNoContent());
        mvc.perform(delete("/api/claims/77")).andExpect(status().isNotFound());
    }

    @Test
    void decisionRecordsUserFromToken() throws Exception {
        when(service.updateStatus(any(), any(), any(), any())).thenReturn(new Claim());
        mvc.perform(patch("/api/claims/1/status").with(manager())
                        .param("status", "APPROVED").param("approvedAmount", "700"))
                .andExpect(status().isOk());
        verify(service).updateStatus(1L, ClaimStatus.APPROVED, new BigDecimal("700"), "gestionnaire1");
    }

    @Test
    void decisionRequiresManagerToken() throws Exception {
        mvc.perform(patch("/api/claims/1/status").param("status", "CLOSED"))
                .andExpect(status().isUnauthorized());
        mvc.perform(patch("/api/claims/1/status").param("status", "CLOSED")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_AGENT"))))
                .andExpect(status().isForbidden());
        verifyNoInteractions(service);
    }

    private static RequestPostProcessor manager() {
        return jwt().jwt(token -> token.claim("preferred_username", "gestionnaire1"))
                .authorities(new SimpleGrantedAuthority("ROLE_GESTIONNAIRE"));
    }
}
