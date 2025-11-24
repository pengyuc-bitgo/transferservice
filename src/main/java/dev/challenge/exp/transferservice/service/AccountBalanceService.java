package dev.challenge.exp.transferservice.service;

import dev.challenge.exp.transferservice.repository.TransferRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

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
    @Transactional(readOnly = true)
    public BigDecimal calculateBalance(String accountId) {
        log.debug("Calculating balance for account: {}", accountId);

        BigDecimal totalIncoming = transferRepository.calculateTotalIncoming(accountId);
        BigDecimal totalOutgoing = transferRepository.calculateTotalOutgoing(accountId);

        BigDecimal balance = totalIncoming.subtract(totalOutgoing);

        log.debug("Account {} balance: incoming={}, outgoing={}, balance={}",
            accountId, totalIncoming, totalOutgoing, balance);

        return balance;
    }

    /**
     * Get total incoming confirmed transfers for an account
     *
     * @param accountId the account ID
     * @return total amount received (excluding fees)
     */
    @Transactional(readOnly = true)
    public BigDecimal getTotalIncoming(String accountId) {
        log.debug("Calculating total incoming for account: {}", accountId);
        return transferRepository.calculateTotalIncoming(accountId);
    }

    /**
     * Get total outgoing confirmed transfers for an account (including fees)
     *
     * @param accountId the account ID
     * @return total amount sent including fees
     */
    @Transactional(readOnly = true)
    public BigDecimal getTotalOutgoing(String accountId) {
        log.debug("Calculating total outgoing for account: {}", accountId);
        return transferRepository.calculateTotalOutgoing(accountId);
    }

    /**
     * Calculate balance details for an account
     *
     * @param accountId the account ID
     * @return BalanceDetails containing incoming, outgoing, and net balance
     */
    @Transactional(readOnly = true)
    public BalanceDetails getBalanceDetails(String accountId) {
        log.debug("Getting balance details for account: {}", accountId);

        BigDecimal incoming = getTotalIncoming(accountId);
        BigDecimal outgoing = getTotalOutgoing(accountId);
        BigDecimal balance = incoming.subtract(outgoing);

        return new BalanceDetails(accountId, incoming, outgoing, balance);
    }

    /**
     * Record class to hold balance details
     */
    public record BalanceDetails(
        String accountId,
        BigDecimal totalIncoming,
        BigDecimal totalOutgoing,
        BigDecimal netBalance
    ) {}
}