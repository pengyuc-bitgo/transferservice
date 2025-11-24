package dev.challenge.exp.transferservice.controller;

import dev.challenge.exp.transferservice.domain.entity.Transfer;
import dev.challenge.exp.transferservice.domain.enums.TransferState;
import dev.challenge.exp.transferservice.service.TransferService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests for TransferController.
 * Tests REST API endpoints with mocked service layer.
 */
@WebMvcTest(TransferController.class)
class TransferControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private TransferService transferService;

    private Transfer testTransfer;

    @BeforeEach
    void setUp() {
        testTransfer = Transfer.builder()
            .id(1L)
            .sourceAccountId("account1")
            .destinationAccountId("account2")
            .value(new BigDecimal("100.00"))
            .fee(new BigDecimal("1.00"))
            .state(TransferState.CONFIRMED)
            .createdAt(LocalDateTime.now())
            .updatedAt(LocalDateTime.now())
            .build();
    }

    @Test
    void testGetTransferById_Success() throws Exception {
        when(transferService.findById(1L)).thenReturn(Optional.of(testTransfer));

        mockMvc.perform(get("/api/v1/transfers/1"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.id").value(1))
            .andExpect(jsonPath("$.sourceAccountId").value("account1"))
            .andExpect(jsonPath("$.destinationAccountId").value("account2"))
            .andExpect(jsonPath("$.value").value(100.00))
            .andExpect(jsonPath("$.fee").value(1.00))
            .andExpect(jsonPath("$.state").value("CONFIRMED"));
    }

    @Test
    void testGetTransferById_NotFound() throws Exception {
        when(transferService.findById(999L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/v1/transfers/999"))
            .andExpect(status().isNotFound());
    }

    @Test
    void testQueryTransfers() throws Exception {
        Page<Transfer> page = new PageImpl<>(List.of(testTransfer));
        when(transferService.queryTransfers(
            any(), any(), any(), any(), any(), any(), any(), any(), any()
        )).thenReturn(page);

        mockMvc.perform(get("/api/v1/transfers")
                .param("sourceAccountId", "account1")
                .param("page", "0")
                .param("size", "20"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.content[0].id").value(1))
            .andExpect(jsonPath("$.content[0].sourceAccountId").value("account1"));
    }

    @Test
    void testGetTransfersBySourceAccount() throws Exception {
        Page<Transfer> page = new PageImpl<>(List.of(testTransfer));
        when(transferService.findBySourceAccount(eq("account1"), any(PageRequest.class)))
            .thenReturn(page);

        mockMvc.perform(get("/api/v1/transfers/source/account1"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.content[0].sourceAccountId").value("account1"));
    }

    @Test
    void testGetTransfersByAccount() throws Exception {
        Page<Transfer> page = new PageImpl<>(List.of(testTransfer));
        when(transferService.findByAccount(eq("account1"), any(PageRequest.class)))
            .thenReturn(page);

        mockMvc.perform(get("/api/v1/transfers/account/account1"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.content").isArray());
    }
}
