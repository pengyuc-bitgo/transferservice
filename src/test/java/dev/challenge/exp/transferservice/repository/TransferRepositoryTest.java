package dev.challenge.exp.transferservice.repository;

import dev.challenge.exp.transferservice.domain.entity.Transfer;
import dev.challenge.exp.transferservice.domain.enums.TransferState;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for TransferRepository.
 * Tests repository query methods with actual database operations.
 */
@DataJpaTest
class TransferRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private TransferRepository transferRepository;

    private Transfer transfer1;
    private Transfer transfer2;
    private Transfer transfer3;

    @BeforeEach
    void setUp() {
        // Create test transfers
        transfer1 = Transfer.builder()
            .sourceAccountId("account1")
            .destinationAccountId("account2")
            .value(new BigDecimal("100.00"))
            .fee(new BigDecimal("1.00"))
            .state(TransferState.CONFIRMED)
            .createdAt(LocalDateTime.now().minusDays(2))
            .updatedAt(LocalDateTime.now().minusDays(2))
            .build();

        transfer2 = Transfer.builder()
            .sourceAccountId("account2")
            .destinationAccountId("account3")
            .value(new BigDecimal("200.00"))
            .fee(new BigDecimal("2.00"))
            .state(TransferState.INITIATED)
            .createdAt(LocalDateTime.now().minusDays(1))
            .updatedAt(LocalDateTime.now().minusDays(1))
            .build();

        transfer3 = Transfer.builder()
            .sourceAccountId("account1")
            .destinationAccountId("account3")
            .value(new BigDecimal("150.00"))
            .fee(new BigDecimal("1.50"))
            .state(TransferState.CONFIRMED)
            .createdAt(LocalDateTime.now())
            .updatedAt(LocalDateTime.now())
            .build();

        entityManager.persist(transfer1);
        entityManager.persist(transfer2);
        entityManager.persist(transfer3);
        entityManager.flush();
    }

    @Test
    void testFindBySourceAccountId() {
        Page<Transfer> result = transferRepository.findBySourceAccountId("account1", PageRequest.of(0, 10));

        assertThat(result.getContent()).hasSize(2);
        assertThat(result.getContent()).extracting(Transfer::getSourceAccountId)
            .containsOnly("account1");
    }

    @Test
    void testFindByDestinationAccountId() {
        Page<Transfer> result = transferRepository.findByDestinationAccountId("account3", PageRequest.of(0, 10));

        assertThat(result.getContent()).hasSize(2);
        assertThat(result.getContent()).extracting(Transfer::getDestinationAccountId)
            .containsOnly("account3");
    }

    @Test
    void testFindByAccountId() {
        Page<Transfer> result = transferRepository.findByAccountId("account2", PageRequest.of(0, 10));

        assertThat(result.getContent()).hasSize(2);
    }

    @Test
    void testFindByState() {
        Page<Transfer> result = transferRepository.findByState(TransferState.CONFIRMED, PageRequest.of(0, 10));

        assertThat(result.getContent()).hasSize(2);
        assertThat(result.getContent()).extracting(Transfer::getState)
            .containsOnly(TransferState.CONFIRMED);
    }

    @Test
    void testCalculateTotalOutgoing() {
        BigDecimal total = transferRepository.calculateTotalOutgoing("account1");

        // account1 sent 100 + 1 (fee) and 150 + 1.5 (fee) = 252.50
        assertThat(total).isEqualByComparingTo(new BigDecimal("252.50"));
    }

    @Test
    void testCalculateTotalIncoming() {
        BigDecimal total = transferRepository.calculateTotalIncoming("account3");

        // account3 received 200 and 150 = 350 (fees not included in incoming)
        assertThat(total).isEqualByComparingTo(new BigDecimal("350.00"));
    }

    @Test
    void testFindConfirmedTransfersByAccountId() {
        List<Transfer> result = transferRepository.findConfirmedTransfersByAccountId("account1");

        assertThat(result).hasSize(2);
        assertThat(result).extracting(Transfer::getState)
            .containsOnly(TransferState.CONFIRMED);
    }

    @Test
    void testCountBySourceAccountId() {
        long count = transferRepository.countBySourceAccountId("account1");

        assertThat(count).isEqualTo(2);
    }

    @Test
    void testCountByState() {
        long count = transferRepository.countByState(TransferState.CONFIRMED);

        assertThat(count).isEqualTo(2);
    }
}
