package dev.challenge.exp.transferservice.service;

import dev.challenge.exp.transferservice.domain.entity.Transfer;
import dev.challenge.exp.transferservice.domain.enums.TransferState;
import dev.challenge.exp.transferservice.repository.TransferRepository;
import dev.challenge.exp.transferservice.repository.TransferSpecification;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

/**
 * Service for managing transfer operations.
 * Provides business logic for querying and updating transfers.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class TransferService {

    private final TransferRepository transferRepository;

    /**
     * Create a new transfer
     *
     * @param transfer the transfer to create
     * @return the created transfer with generated ID
     */
    @Transactional
    public Transfer createTransfer(Transfer transfer) {
        log.info("Creating new transfer from {} to {} with value {}",
            transfer.getSourceAccountId(), transfer.getDestinationAccountId(), transfer.getValue());
        return transferRepository.save(transfer);
    }

    /**
     * Update the state of an existing transfer
     *
     * @param transferId the ID of the transfer to update
     * @param newState   the new state
     * @return the updated transfer
     * @throws IllegalArgumentException if transfer not found
     */
    @Transactional
    public Transfer updateTransferState(Long transferId, TransferState newState) {
        log.info("Updating transfer {} to state {}", transferId, newState);

        Transfer transfer = transferRepository.findById(transferId)
            .orElseThrow(() -> new IllegalArgumentException("Transfer not found with ID: " + transferId));

        TransferState oldState = transfer.getState();
        transfer.setState(newState);
        Transfer updated = transferRepository.save(transfer);

        log.info("Transfer {} state updated from {} to {}", transferId, oldState, newState);
        return updated;
    }

    /**
     * Find a transfer by ID
     *
     * @param id the transfer ID
     * @return Optional containing the transfer if found
     */
    @Transactional(readOnly = true)
    public Optional<Transfer> findById(Long id) {
        return transferRepository.findById(id);
    }

    /**
     * Query transfers with multiple optional filters and pagination
     *
     * @param sourceAccountId      optional source account filter
     * @param destinationAccountId optional destination account filter
     * @param accountId            optional account filter (either source or destination)
     * @param state                optional state filter
     * @param minValue             optional minimum value filter
     * @param maxValue             optional maximum value filter
     * @param startDate            optional start date filter
     * @param endDate              optional end date filter
     * @param pageable             pagination and sorting parameters
     * @return page of transfers matching the criteria
     */
    @Transactional(readOnly = true)
    public Page<Transfer> queryTransfers(
        String sourceAccountId,
        String destinationAccountId,
        String accountId,
        TransferState state,
        BigDecimal minValue,
        BigDecimal maxValue,
        LocalDateTime startDate,
        LocalDateTime endDate,
        Pageable pageable
    ) {
        log.debug("Querying transfers with filters - sourceAccount: {}, destAccount: {}, accountId: {}, " +
                "state: {}, minValue: {}, maxValue: {}, startDate: {}, endDate: {}",
            sourceAccountId, destinationAccountId, accountId, state, minValue, maxValue, startDate, endDate);

        Specification<Transfer> specification = TransferSpecification.buildSpecification(
            sourceAccountId, destinationAccountId, accountId, state,
            minValue, maxValue, startDate, endDate
        );

        return transferRepository.findAll(specification, pageable);
    }

    /**
     * Get all transfers for a specific source account
     *
     * @param sourceAccountId the source account ID
     * @param pageable        pagination and sorting parameters
     * @return page of transfers from the source account
     */
    @Transactional(readOnly = true)
    public Page<Transfer> findBySourceAccount(String sourceAccountId, Pageable pageable) {
        log.debug("Finding transfers for source account: {}", sourceAccountId);
        return transferRepository.findBySourceAccountId(sourceAccountId, pageable);
    }

    /**
     * Get all transfers for a specific destination account
     *
     * @param destinationAccountId the destination account ID
     * @param pageable             pagination and sorting parameters
     * @return page of transfers to the destination account
     */
    @Transactional(readOnly = true)
    public Page<Transfer> findByDestinationAccount(String destinationAccountId, Pageable pageable) {
        log.debug("Finding transfers for destination account: {}", destinationAccountId);
        return transferRepository.findByDestinationAccountId(destinationAccountId, pageable);
    }

    /**
     * Get all transfers involving an account (either as source or destination)
     *
     * @param accountId the account ID
     * @param pageable  pagination and sorting parameters
     * @return page of transfers involving the account
     */
    @Transactional(readOnly = true)
    public Page<Transfer> findByAccount(String accountId, Pageable pageable) {
        log.debug("Finding transfers for account: {}", accountId);
        return transferRepository.findByAccountId(accountId, pageable);
    }

    /**
     * Get transfers within a time range
     *
     * @param startDate start of the time range
     * @param endDate   end of the time range
     * @param pageable  pagination and sorting parameters
     * @return page of transfers within the time range
     */
    @Transactional(readOnly = true)
    public Page<Transfer> findByDateRange(LocalDateTime startDate, LocalDateTime endDate, Pageable pageable) {
        log.debug("Finding transfers between {} and {}", startDate, endDate);
        return transferRepository.findByCreatedAtBetween(startDate, endDate, pageable);
    }

    /**
     * Get all transfers
     *
     * @param pageable pagination and sorting parameters
     * @return page of all transfers
     */
    @Transactional(readOnly = true)
    public Page<Transfer> findAll(Pageable pageable) {
        return transferRepository.findAll(pageable);
    }

    /**
     * Get transfer statistics for an account
     *
     * @param accountId the account ID
     * @return count of transfers involving the account
     */
    @Transactional(readOnly = true)
    public long countTransfersByAccount(String accountId) {
        long sourceCount = transferRepository.countBySourceAccountId(accountId);
        long destCount = transferRepository.countByDestinationAccountId(accountId);
        return sourceCount + destCount;
    }
}