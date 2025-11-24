package dev.challenge.exp.transferservice.service;

import dev.challenge.exp.transferservice.repository.TransferRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service for calculating account balances based on confirmed transfers.
 * Balance is computed from the difference between incoming and outgoing transfers.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AccountBalanceService {

    private final TransferRepository transferRepository;

    /**
     * Calculate the net balance for an account based on confirmed transfers.
     * Balance = Total Incoming - (Total Outgoing + Fees)
     *
     * @param accountId the account ID
     * @return the net balance (can be negative if more was sent than received)
     */
    public double calculateBalance(String accountId) {
        //TODO: Implementations
    }

    /**
     * Record class to hold balance details
     */
    public record BalanceDetails(
        String accountId,
        double totalIncoming,
        double totalOutgoing,
        double netBalance
    ) {}
}