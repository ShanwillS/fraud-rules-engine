package com.shanwillslabbert.fraud_rules_engine.domain.services;

import com.shanwillslabbert.fraud_rules_engine.domain.enums.TransactionType;
import com.shanwillslabbert.fraud_rules_engine.domain.model.Transaction;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface TransactionHistoryService {

    /**
     * Stores the transaction history, including the final fraud determination.
     * @param tx The transaction domain model.
     * @param isFraud Whether the transaction was flagged as fraud.
     * @param triggeredRules Comma-separated list of rule names that failed.
     * @return The saved Transaction model (e.g., with generated ID).
     */
    Transaction add(Transaction tx, boolean isFraud, String triggeredRules);

    BigDecimal sumForCurrentMonth(Long accountId);

    Optional<Transaction> findMostRecentTransaction(Long accountId);

    // Count all transactions (all types)
    int countTransactionsWithin(Long accountId, int timeframeMinutes);

    // Count by type and timeframe (used by VelocityRule)
    int countTransactions(Long accountId, int timeframeMinutes, TransactionType type);

    // Retrieve all transactions for the account in timeframe
    List<Transaction> getTransactionsInWindow(Long accountId, int timeframeMinutes);

    // Count amounts above threshold
    int countAmountAbove(Long accountId, BigDecimal thresholdAmount);

}
