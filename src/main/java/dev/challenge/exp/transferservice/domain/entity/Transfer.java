package dev.challenge.exp.transferservice.domain.entity;

import dev.challenge.exp.transferservice.domain.enums.TransferState;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * JPA Entity representing a financial transfer between two user accounts.
 * Contains source and destination account information, transfer values, and state tracking.
 */
@Entity
@Table(name = "transfers", indexes = {
    @Index(name = "idx_source_account", columnList = "sourceAccountId"),
    @Index(name = "idx_destination_account", columnList = "destinationAccountId"),
    @Index(name = "idx_created_at", columnList = "createdAt"),
    @Index(name = "idx_state", columnList = "state"),
    @Index(name = "idx_value", columnList = "value")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Transfer implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Source user account identifier
     */
    @NotBlank(message = "Source account ID cannot be blank")
    @Column(nullable = false, length = 100)
    private String sourceAccountId;

    /**
     * Destination user account identifier
     */
    @NotBlank(message = "Destination account ID cannot be blank")
    @Column(nullable = false, length = 100)
    private String destinationAccountId;

    /**
     * Transfer amount (excluding fees)
     */
    @NotNull(message = "Transfer value cannot be null")
    @Column(nullable = false, precision = 19, scale = 4)
    private BigDecimal value;

    /**
     * Transfer fee amount
     */
    @NotNull(message = "Transfer fee cannot be null")
    @Column(nullable = false, precision = 19, scale = 4)
    private BigDecimal fee;

    /**
     * Current state of the transfer
     */
    @NotNull(message = "Transfer state cannot be null")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TransferState state;

    /**
     * Timestamp when the transfer was created
     */
    @NotNull(message = "Created timestamp cannot be null")
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /**
     * Timestamp when the transfer was last updated
     */
    @NotNull(message = "Updated timestamp cannot be null")
    @Column(nullable = false)
    private LocalDateTime updatedAt;

    /**
     * Optional transaction reference or ID from external system
     */
    @Column(length = 255)
    private String transactionReference;

    /**
     * Optional description or notes about the transfer
     */
    @Column(length = 500)
    private String description;

    /**
     * JPA lifecycle callback to set createdAt and updatedAt before persist
     */
    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        this.createdAt = now;
        this.updatedAt = now;
        if (this.state == null) {
            this.state = TransferState.INITIATED;
        }
    }

    /**
     * JPA lifecycle callback to update updatedAt before update
     */
    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * Calculate the total amount including fees
     *
     * @return total transfer amount (value + fee)
     */
    public BigDecimal getTotalAmount() {
        return this.value.add(this.fee);
    }
}