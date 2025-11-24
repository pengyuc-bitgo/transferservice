package dev.challenge.exp.transferservice.controller;

import dev.challenge.exp.transferservice.dto.AccountBalanceDTO;
import dev.challenge.exp.transferservice.service.AccountBalanceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST Controller for account balance operations.
 * Provides endpoints for calculating and retrieving account balances.
 */
@RestController
@RequestMapping("/api/v1/balances")
@RequiredArgsConstructor
@Slf4j
public class AccountBalanceController {

    private final AccountBalanceService accountBalanceService;

    /**
     * Get balance details for an account.
     * Includes total incoming, total outgoing, and net balance.
     *
     * @param accountId the account ID
     * @return balance details DTO
     */
    @GetMapping("/{accountId}")
    public ResponseEntity<AccountBalanceDTO> getAccountBalance(@PathVariable String accountId) {
        log.info("Getting balance for account: {}", accountId);

        AccountBalanceService.BalanceDetails details = accountBalanceService.getBalanceDetails(accountId);

        AccountBalanceDTO response = AccountBalanceDTO.builder()
            .accountId(details.accountId())
            .totalIncoming(details.totalIncoming())
            .totalOutgoing(details.totalOutgoing())
            .netBalance(details.netBalance())
            .build();

        return ResponseEntity.ok(response);
    }
}
