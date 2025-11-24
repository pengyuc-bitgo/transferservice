package dev.challenge.exp.transferservice.controller;

import dev.challenge.exp.transferservice.domain.entity.Transfer;
import dev.challenge.exp.transferservice.domain.enums.TransferState;
import dev.challenge.exp.transferservice.dto.TransferDTO;
import dev.challenge.exp.transferservice.service.TransferService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * REST Controller for transfer query operations.
 * Provides endpoints for querying transfers with various filters and sorting options.
 */
@RestController
@RequestMapping("/api/v1/transfers")
@RequiredArgsConstructor
@Slf4j
public class TransferController {

    private final TransferService transferService;

    /**
     * Query transfers with multiple optional filters.
     * Supports pagination and sorting by time or value.
     *
     * @param sourceAccountId      filter by source account
     * @param destinationAccountId filter by destination account
     * @param accountId            filter by account (either source or destination)
     * @param state                filter by transfer state
     * @param minValue             filter by minimum value
     * @param maxValue             filter by maximum value
     * @param startDate            filter by start date
     * @param endDate              filter by end date
     * @param page                 page number (0-indexed)
     * @param size                 page size
     * @param sortBy               field to sort by (createdAt or value)
     * @param sortDirection        sort direction (ASC or DESC)
     * @return page of transfer DTOs
     */
    @GetMapping
    public ResponseEntity<Page<TransferDTO>> queryTransfers(
        @RequestParam(required = false) String sourceAccountId,
        @RequestParam(required = false) String destinationAccountId,
        @RequestParam(required = false) String accountId,
        @RequestParam(required = false) TransferState state,
        @RequestParam(required = false) BigDecimal minValue,
        @RequestParam(required = false) BigDecimal maxValue,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "20") int size,
        @RequestParam(defaultValue = "createdAt") String sortBy,
        @RequestParam(defaultValue = "DESC") String sortDirection
    ) {
        log.info("Querying transfers - sourceAccount: {}, destAccount: {}, accountId: {}, state: {}, " +
                "minValue: {}, maxValue: {}, startDate: {}, endDate: {}, page: {}, size: {}, sortBy: {}, sortDirection: {}",
            sourceAccountId, destinationAccountId, accountId, state, minValue, maxValue,
            startDate, endDate, page, size, sortBy, sortDirection);

        // Validate and create Sort
        Sort.Direction direction = Sort.Direction.fromString(sortDirection);
        Sort sort = Sort.by(direction, sortBy);
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<Transfer> transfers = transferService.queryTransfers(
            sourceAccountId, destinationAccountId, accountId, state,
            minValue, maxValue, startDate, endDate, pageable
        );

        Page<TransferDTO> response = transfers.map(TransferDTO::fromEntity);

        return ResponseEntity.ok(response);
    }

    /**
     * Get a specific transfer by ID
     *
     * @param id the transfer ID
     * @return transfer DTO or 404 if not found
     */
    @GetMapping("/{id}")
    public ResponseEntity<TransferDTO> getTransferById(@PathVariable Long id) {
        log.info("Getting transfer by ID: {}", id);

        return transferService.findById(id)
            .map(TransferDTO::fromEntity)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Get transfers by source account
     *
     * @param sourceAccountId the source account ID
     * @param page            page number
     * @param size            page size
     * @param sortBy          field to sort by
     * @param sortDirection   sort direction
     * @return page of transfer DTOs
     */
    @GetMapping("/source/{sourceAccountId}")
    public ResponseEntity<Page<TransferDTO>> getTransfersBySourceAccount(
        @PathVariable String sourceAccountId,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "20") int size,
        @RequestParam(defaultValue = "createdAt") String sortBy,
        @RequestParam(defaultValue = "DESC") String sortDirection
    ) {
        log.info("Getting transfers for source account: {}", sourceAccountId);

        Sort.Direction direction = Sort.Direction.fromString(sortDirection);
        Sort sort = Sort.by(direction, sortBy);
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<Transfer> transfers = transferService.findBySourceAccount(sourceAccountId, pageable);
        Page<TransferDTO> response = transfers.map(TransferDTO::fromEntity);

        return ResponseEntity.ok(response);
    }

    /**
     * Get transfers by destination account
     *
     * @param destinationAccountId the destination account ID
     * @param page                 page number
     * @param size                 page size
     * @param sortBy               field to sort by
     * @param sortDirection        sort direction
     * @return page of transfer DTOs
     */
    @GetMapping("/destination/{destinationAccountId}")
    public ResponseEntity<Page<TransferDTO>> getTransfersByDestinationAccount(
        @PathVariable String destinationAccountId,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "20") int size,
        @RequestParam(defaultValue = "createdAt") String sortBy,
        @RequestParam(defaultValue = "DESC") String sortDirection
    ) {
        log.info("Getting transfers for destination account: {}", destinationAccountId);

        Sort.Direction direction = Sort.Direction.fromString(sortDirection);
        Sort sort = Sort.by(direction, sortBy);
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<Transfer> transfers = transferService.findByDestinationAccount(destinationAccountId, pageable);
        Page<TransferDTO> response = transfers.map(TransferDTO::fromEntity);

        return ResponseEntity.ok(response);
    }

    /**
     * Get transfers involving an account (either as source or destination)
     *
     * @param accountId     the account ID
     * @param page          page number
     * @param size          page size
     * @param sortBy        field to sort by
     * @param sortDirection sort direction
     * @return page of transfer DTOs
     */
    @GetMapping("/account/{accountId}")
    public ResponseEntity<Page<TransferDTO>> getTransfersByAccount(
        @PathVariable String accountId,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "20") int size,
        @RequestParam(defaultValue = "createdAt") String sortBy,
        @RequestParam(defaultValue = "DESC") String sortDirection
    ) {
        log.info("Getting transfers for account: {}", accountId);

        Sort.Direction direction = Sort.Direction.fromString(sortDirection);
        Sort sort = Sort.by(direction, sortBy);
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<Transfer> transfers = transferService.findByAccount(accountId, pageable);
        Page<TransferDTO> response = transfers.map(TransferDTO::fromEntity);

        return ResponseEntity.ok(response);
    }
}
