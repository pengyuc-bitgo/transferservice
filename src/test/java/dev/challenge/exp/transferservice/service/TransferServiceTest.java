package dev.challenge.exp.transferservice.service;

import dev.challenge.exp.transferservice.domain.entity.Transfer;
import dev.challenge.exp.transferservice.domain.enums.TransferState;
import dev.challenge.exp.transferservice.repository.TransferRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for TransferService.
 * Tests business logic with mocked dependencies.
 */
@ExtendWith(MockitoExtension.class)
class TransferServiceTest {

    @Mock
    private TransferRepository transferRepository;

    @InjectMocks
    private TransferService transferService;

    private Transfer testTransfer;

    @BeforeEach
    void setUp() {
        testTransfer = Transfer.builder()
            .id(1L)
            .sourceAccountId("account1")
            .destinationAccountId("account2")
            .value(new BigDecimal("100.00"))
            .fee(new BigDecimal("1.00"))
            .state(TransferState.INITIATED)
            .createdAt(LocalDateTime.now())
            .updatedAt(LocalDateTime.now())
            .build();
    }

    @Test
    void testCreateTransfer() {
        when(transferRepository.save(any(Transfer.class))).thenReturn(testTransfer);

        Transfer result = transferService.createTransfer(testTransfer);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        verify(transferRepository, times(1)).save(testTransfer);
    }

    @Test
    void testUpdateTransferState_Success() {
        when(transferRepository.findById(1L)).thenReturn(Optional.of(testTransfer));
        when(transferRepository.save(any(Transfer.class))).thenReturn(testTransfer);

        Transfer result = transferService.updateTransferState(1L, TransferState.SIGNED);

        assertThat(result).isNotNull();
        assertThat(result.getState()).isEqualTo(TransferState.SIGNED);
        verify(transferRepository, times(1)).findById(1L);
        verify(transferRepository, times(1)).save(any(Transfer.class));
    }

    @Test
    void testUpdateTransferState_TransferNotFound() {
        when(transferRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> transferService.updateTransferState(999L, TransferState.SIGNED))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("Transfer not found");

        verify(transferRepository, times(1)).findById(999L);
        verify(transferRepository, never()).save(any(Transfer.class));
    }

    @Test
    void testFindById() {
        when(transferRepository.findById(1L)).thenReturn(Optional.of(testTransfer));

        Optional<Transfer> result = transferService.findById(1L);

        assertThat(result).isPresent();
        assertThat(result.get().getId()).isEqualTo(1L);
        verify(transferRepository, times(1)).findById(1L);
    }

    @Test
    void testFindBySourceAccount() {
        Page<Transfer> page = new PageImpl<>(List.of(testTransfer));
        Pageable pageable = PageRequest.of(0, 10);
        when(transferRepository.findBySourceAccountId("account1", pageable)).thenReturn(page);

        Page<Transfer> result = transferService.findBySourceAccount("account1", pageable);

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getSourceAccountId()).isEqualTo("account1");
        verify(transferRepository, times(1)).findBySourceAccountId("account1", pageable);
    }

    @Test
    void testFindByAccount() {
        Page<Transfer> page = new PageImpl<>(List.of(testTransfer));
        Pageable pageable = PageRequest.of(0, 10);
        when(transferRepository.findByAccountId("account1", pageable)).thenReturn(page);

        Page<Transfer> result = transferService.findByAccount("account1", pageable);

        assertThat(result.getContent()).hasSize(1);
        verify(transferRepository, times(1)).findByAccountId("account1", pageable);
    }

    @Test
    void testCountTransfersByAccount() {
        when(transferRepository.countBySourceAccountId("account1")).thenReturn(3L);
        when(transferRepository.countByDestinationAccountId("account1")).thenReturn(2L);

        long count = transferService.countTransfersByAccount("account1");

        assertThat(count).isEqualTo(5L);
        verify(transferRepository, times(1)).countBySourceAccountId("account1");
        verify(transferRepository, times(1)).countByDestinationAccountId("account1");
    }
}
