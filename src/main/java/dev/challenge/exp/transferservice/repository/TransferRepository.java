package dev.challenge.exp.transferservice.repository;

import dev.challenge.exp.transferservice.domain.entity.Transfer;
import dev.challenge.exp.transferservice.domain.enums.TransferState;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Repository interface for Transfer entity operations.
 * Provides query methods for finding transfers by various criteria.
 * Extends JpaSpecificationExecutor for complex dynamic queries.
 */
@Repository
public interface TransferRepository extends JpaRepository<Transfer, Long>, JpaSpecificationExecutor<Transfer> {

    /**
     * Find all transfers for a source account
     */
    Page<Transfer> findBySourceAccountId(String sourceAccountId, Pageable pageable);

    /**
     * Find all transfers for a destination account
     */
    Page<Transfer> findByDestinationAccountId(String destinationAccountId, Pageable pageable);

    /**
     * Find transfers where the account is either source or destination
     */
    @Query("SELECT t FROM Transfer t WHERE t.sourceAccountId = :accountId OR t.destinationAccountId = :accountId")
    Page<Transfer> findByAccountId(@Param("accountId") String accountId, Pageable pageable);

    /**
     * Find transfers by source account and state
     */
    Page<Transfer> findBySourceAccountIdAndState(String sourceAccountId, TransferState state, Pageable pageable);

    /**
     * Find transfers by destination account and state
     */
    Page<Transfer> findByDestinationAccountIdAndState(String destinationAccountId, TransferState state, Pageable pageable);

    /**
     * Find transfers within a time range
     */
    @Query("SELECT t FROM Transfer t WHERE t.createdAt BETWEEN :startDate AND :endDate")
    Page<Transfer> findByCreatedAtBetween(
        @Param("startDate") LocalDateTime startDate,
        @Param("endDate") LocalDateTime endDate,
        Pageable pageable
    );

    /**
     * Find transfers by source account within a time range
     */
    @Query("SELECT t FROM Transfer t WHERE t.sourceAccountId = :accountId " +
           "AND t.createdAt BETWEEN :startDate AND :endDate")
    Page<Transfer> findBySourceAccountIdAndCreatedAtBetween(
        @Param("accountId") String accountId,
        @Param("startDate") LocalDateTime startDate,
        @Param("endDate") LocalDateTime endDate,
        Pageable pageable
    );

    /**
     * Find transfers by destination account within a time range
     */
    @Query("SELECT t FROM Transfer t WHERE t.destinationAccountId = :accountId " +
           "AND t.createdAt BETWEEN :startDate AND :endDate")
    Page<Transfer> findByDestinationAccountIdAndCreatedAtBetween(
        @Param("accountId") String accountId,
        @Param("startDate") LocalDateTime startDate,
        @Param("endDate") LocalDateTime endDate,
        Pageable pageable
    );

    /**
     * Find transfers by value range
     */
    @Query("SELECT t FROM Transfer t WHERE t.value BETWEEN :minValue AND :maxValue")
    Page<Transfer> findByValueBetween(
        @Param("minValue") BigDecimal minValue,
        @Param("maxValue") BigDecimal maxValue,
        Pageable pageable
    );

    /**
     * Find confirmed transfers for calculating account balance
     */
    @Query("SELECT t FROM Transfer t WHERE " +
           "(t.sourceAccountId = :accountId OR t.destinationAccountId = :accountId) " +
           "AND t.state = 'CONFIRMED'")
    List<Transfer> findConfirmedTransfersByAccountId(@Param("accountId") String accountId);

    /**
     * Calculate total outgoing confirmed transfers for an account
     */
    @Query("SELECT COALESCE(SUM(t.value + t.fee), 0) FROM Transfer t WHERE " +
           "t.sourceAccountId = :accountId AND t.state = 'CONFIRMED'")
    BigDecimal calculateTotalOutgoing(@Param("accountId") String accountId);

    /**
     * Calculate total incoming confirmed transfers for an account
     */
    @Query("SELECT COALESCE(SUM(t.value), 0) FROM Transfer t WHERE " +
           "t.destinationAccountId = :accountId AND t.state = 'CONFIRMED'")
    BigDecimal calculateTotalIncoming(@Param("accountId") String accountId);

    /**
     * Find transfers by state
     */
    Page<Transfer> findByState(TransferState state, Pageable pageable);

    /**
     * Count transfers by source account
     */
    long countBySourceAccountId(String sourceAccountId);

    /**
     * Count transfers by destination account
     */
    long countByDestinationAccountId(String destinationAccountId);

    /**
     * Count transfers by state
     */
    long countByState(TransferState state);
}