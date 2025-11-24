package dev.challenge.exp.transferservice.domain.enums;

/**
 * Represents the lifecycle states of a transfer.
 * A transfer progresses through these states from initiation to confirmation.
 */
public enum TransferState {
    /**
     * Transfer has been initiated but not yet signed
     */
    INITIATED,

    /**
     * Transfer has been signed by the user
     */
    SIGNED,

    /**
     * Transfer has been broadcasted to the network
     */
    BROADCASTED,

    /**
     * Transfer has been confirmed on the network
     */
    CONFIRMED
}