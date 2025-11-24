package dev.challenge.exp.transferservice.dto;

import dev.challenge.exp.transferservice.domain.entity.Transfer;
import dev.challenge.exp.transferservice.domain.enums.TransferState;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Data Transfer Object for Transfer entity.
 * Used for API responses to avoid exposing entity details.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TransferDTO {

    private Long id;
    private String sourceAccountId;
    private String destinationAccountId;
    private BigDecimal value;
    private BigDecimal fee;
    private BigDecimal totalAmount;
    private TransferState state;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String transactionReference;
    private String description;

    /**
     * Create DTO from entity
     */
    public static TransferDTO fromEntity(Transfer transfer) {
        return TransferDTO.builder()
            .id(transfer.getId())
            .sourceAccountId(transfer.getSourceAccountId())
            .destinationAccountId(transfer.getDestinationAccountId())
            .value(transfer.getValue())
            .fee(transfer.getFee())
            .totalAmount(transfer.getTotalAmount())
            .state(transfer.getState())
            .createdAt(transfer.getCreatedAt())
            .updatedAt(transfer.getUpdatedAt())
            .transactionReference(transfer.getTransactionReference())
            .description(transfer.getDescription())
            .build();
    }
}