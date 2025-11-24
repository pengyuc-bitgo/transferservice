package dev.challenge.exp.transferservice.repository;

import dev.challenge.exp.transferservice.domain.entity.Transfer;
import dev.challenge.exp.transferservice.domain.enums.TransferState;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Specification builder for complex Transfer queries.
 * Provides methods to construct dynamic queries based on multiple optional criteria.
 */
public class TransferSpecification {

    /**
     * Build a specification for querying transfers with multiple optional filters
     *
     * @param sourceAccountId     Optional source account filter
     * @param destinationAccountId Optional destination account filter
     * @param accountId           Optional filter for transfers involving this account (either as source or destination)
     * @param state               Optional state filter
     * @param minValue            Optional minimum value filter
     * @param maxValue            Optional maximum value filter
     * @param startDate           Optional start date filter
     * @param endDate             Optional end date filter
     * @return Specification for querying transfers
     */
    public static Specification<Transfer> buildSpecification(
        String sourceAccountId,
        String destinationAccountId,
        String accountId,
        TransferState state,
        BigDecimal minValue,
        BigDecimal maxValue,
        LocalDateTime startDate,
        LocalDateTime endDate
    ) {
        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            // Account filters (mutually exclusive with source/destination)
            if (accountId != null && !accountId.isBlank()) {
                Predicate sourceMatch = criteriaBuilder.equal(root.get("sourceAccountId"), accountId);
                Predicate destMatch = criteriaBuilder.equal(root.get("destinationAccountId"), accountId);
                predicates.add(criteriaBuilder.or(sourceMatch, destMatch));
            } else {
                // Only apply source/dest filters if accountId is not specified
                if (sourceAccountId != null && !sourceAccountId.isBlank()) {
                    predicates.add(criteriaBuilder.equal(root.get("sourceAccountId"), sourceAccountId));
                }

                if (destinationAccountId != null && !destinationAccountId.isBlank()) {
                    predicates.add(criteriaBuilder.equal(root.get("destinationAccountId"), destinationAccountId));
                }
            }

            // State filter
            if (state != null) {
                predicates.add(criteriaBuilder.equal(root.get("state"), state));
            }

            // Value range filter
            if (minValue != null) {
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.get("value"), minValue));
            }
            if (maxValue != null) {
                predicates.add(criteriaBuilder.lessThanOrEqualTo(root.get("value"), maxValue));
            }

            // Date range filter
            if (startDate != null) {
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.get("createdAt"), startDate));
            }
            if (endDate != null) {
                predicates.add(criteriaBuilder.lessThanOrEqualTo(root.get("createdAt"), endDate));
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }
}