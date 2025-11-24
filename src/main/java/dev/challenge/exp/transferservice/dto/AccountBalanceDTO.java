package dev.challenge.exp.transferservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Data Transfer Object for account balance information.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AccountBalanceDTO {

    private String accountId;
    private BigDecimal totalIncoming;
    private BigDecimal totalOutgoing;
    private BigDecimal netBalance;
}