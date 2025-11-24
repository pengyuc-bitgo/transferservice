package dev.challenge.exp.transferservice.kafka.dto;

import dev.challenge.exp.transferservice.domain.enums.TransferState;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Message structure for transfer state updates received from Kafka.
 * This DTO represents the payload of messages consumed from the transfer-state-updates topic.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TransferStateUpdateMessage implements Serializable {

    /**
     * The ID of the transfer being updated
     */
    private Long transferId;

    /**
     * The new state of the transfer
     */
    private TransferState newState;

    /**
     * Optional previous state for validation
     */
    private TransferState previousState;

    /**
     * Timestamp when the state change occurred
     */
    private LocalDateTime timestamp;

    /**
     * Optional transaction reference
     */
    private String transactionReference;

    /**
     * Optional reason or description for the state change
     */
    private String reason;
}
