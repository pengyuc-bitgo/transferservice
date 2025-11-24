package dev.challenge.exp.transferservice.kafka;

import dev.challenge.exp.transferservice.domain.entity.Transfer;
import dev.challenge.exp.transferservice.domain.enums.TransferState;
import dev.challenge.exp.transferservice.kafka.dto.TransferStateUpdateMessage;
import dev.challenge.exp.transferservice.service.TransferService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * Kafka consumer for processing transfer state update messages.
 * Listens to the transfer-state-updates topic and updates transfer states in the database.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class TransferStateUpdateConsumer {

    private final TransferService transferService;

    /**
     * Process transfer state update messages from Kafka.
     * Updates the transfer state in the database if the transfer exists.
     *
     * @param message        the transfer state update message
     * @param partition      the Kafka partition
     * @param offset         the message offset
     * @param acknowledgment manual acknowledgment for the message
     */
    @KafkaListener(
        topics = "${app.kafka.topic.transfer-state-updates}",
        groupId = "${app.kafka.consumer.group-id}",
        containerFactory = "kafkaListenerContainerFactory"
    )
    public void consumeTransferStateUpdate(
        @Payload TransferStateUpdateMessage message,
        @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
        @Header(KafkaHeaders.OFFSET) long offset,
        Acknowledgment acknowledgment
    ) {
        log.info("Received transfer state update - transferId: {}, newState: {}, partition: {}, offset: {}",
            message.getTransferId(), message.getNewState(), partition, offset);

        try {
            // Validate message
            if (message.getTransferId() == null) {
                log.error("Invalid message: transferId is null");
                acknowledgment.acknowledge();
                return;
            }

            if (message.getNewState() == null) {
                log.error("Invalid message: newState is null for transferId: {}", message.getTransferId());
                acknowledgment.acknowledge();
                return;
            }

            // Check if transfer exists
            Optional<Transfer> transferOpt = transferService.findById(message.getTransferId());

            if (transferOpt.isEmpty()) {
                log.warn("Transfer not found with ID: {}. Skipping update.", message.getTransferId());
                acknowledgment.acknowledge();
                return;
            }

            Transfer transfer = transferOpt.get();
            TransferState currentState = transfer.getState();

            // Validate state transition if previousState is provided
            if (message.getPreviousState() != null && !currentState.equals(message.getPreviousState())) {
                log.warn("State mismatch for transfer {}: expected {}, but current state is {}. Proceeding with update.",
                    message.getTransferId(), message.getPreviousState(), currentState);
            }

            // Check if already in the target state
            if (currentState.equals(message.getNewState())) {
                log.info("Transfer {} is already in state {}. No update needed.",
                    message.getTransferId(), message.getNewState());
                acknowledgment.acknowledge();
                return;
            }

            // Update transfer state
            transferService.updateTransferState(message.getTransferId(), message.getNewState());

            log.info("Successfully updated transfer {} from state {} to {}",
                message.getTransferId(), currentState, message.getNewState());

            // Acknowledge message after successful processing
            acknowledgment.acknowledge();

        } catch (Exception e) {
            log.error("Error processing transfer state update for transferId: {}, newState: {}",
                message.getTransferId(), message.getNewState(), e);

            // Don't acknowledge - message will be reprocessed
            // In production, you might want to implement a dead letter queue (DLQ) after N retries
            throw new RuntimeException("Failed to process transfer state update", e);
        }
    }
}
