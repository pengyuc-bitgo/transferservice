package dev.challenge.exp.transferservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Data Transfer Object for account balance information.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AccountBalanceDTO {

    private String accountId;
    private double totalIncoming;
    private double totalOutgoing;
    private double netBalance;
}