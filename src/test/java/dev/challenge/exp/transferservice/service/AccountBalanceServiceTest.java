package dev.challenge.exp.transferservice.service;

import dev.challenge.exp.transferservice.repository.TransferRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

/**
 * Unit tests for AccountBalanceService.
 */
@ExtendWith(MockitoExtension.class)
class AccountBalanceServiceTest {

    @Mock
    private TransferRepository transferRepository;

    @InjectMocks
    private AccountBalanceService accountBalanceService;

    @Test
    void testCalculateBalance() {
        String accountId = "account1";
        BigDecimal incoming = new BigDecimal("500.00");
        BigDecimal outgoing = new BigDecimal("300.00");

        when(transferRepository.calculateTotalIncoming(accountId)).thenReturn(incoming);
        when(transferRepository.calculateTotalOutgoing(accountId)).thenReturn(outgoing);

        BigDecimal balance = accountBalanceService.calculateBalance(accountId);

        assertThat(balance).isEqualByComparingTo(new BigDecimal("200.00"));
        verify(transferRepository, times(1)).calculateTotalIncoming(accountId);
        verify(transferRepository, times(1)).calculateTotalOutgoing(accountId);
    }

    @Test
    void testCalculateBalance_Negative() {
        String accountId = "account2";
        BigDecimal incoming = new BigDecimal("100.00");
        BigDecimal outgoing = new BigDecimal("300.00");

        when(transferRepository.calculateTotalIncoming(accountId)).thenReturn(incoming);
        when(transferRepository.calculateTotalOutgoing(accountId)).thenReturn(outgoing);

        BigDecimal balance = accountBalanceService.calculateBalance(accountId);

        assertThat(balance).isEqualByComparingTo(new BigDecimal("-200.00"));
    }

    @Test
    void testGetTotalIncoming() {
        String accountId = "account1";
        BigDecimal incoming = new BigDecimal("500.00");

        when(transferRepository.calculateTotalIncoming(accountId)).thenReturn(incoming);

        BigDecimal result = accountBalanceService.getTotalIncoming(accountId);

        assertThat(result).isEqualByComparingTo(incoming);
        verify(transferRepository, times(1)).calculateTotalIncoming(accountId);
    }

    @Test
    void testGetTotalOutgoing() {
        String accountId = "account1";
        BigDecimal outgoing = new BigDecimal("300.00");

        when(transferRepository.calculateTotalOutgoing(accountId)).thenReturn(outgoing);

        BigDecimal result = accountBalanceService.getTotalOutgoing(accountId);

        assertThat(result).isEqualByComparingTo(outgoing);
        verify(transferRepository, times(1)).calculateTotalOutgoing(accountId);
    }

    @Test
    void testGetBalanceDetails() {
        String accountId = "account1";
        BigDecimal incoming = new BigDecimal("500.00");
        BigDecimal outgoing = new BigDecimal("300.00");

        when(transferRepository.calculateTotalIncoming(accountId)).thenReturn(incoming);
        when(transferRepository.calculateTotalOutgoing(accountId)).thenReturn(outgoing);

        AccountBalanceService.BalanceDetails details = accountBalanceService.getBalanceDetails(accountId);

        assertThat(details.accountId()).isEqualTo(accountId);
        assertThat(details.totalIncoming()).isEqualByComparingTo(incoming);
        assertThat(details.totalOutgoing()).isEqualByComparingTo(outgoing);
        assertThat(details.netBalance()).isEqualByComparingTo(new BigDecimal("200.00"));
    }
}
