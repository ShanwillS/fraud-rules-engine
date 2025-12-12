package com.shanwillslabbert.fraud_rules_engine.infrastructure.db.stub;

import com.shanwillslabbert.fraud_rules_engine.domain.enums.TransactionType;
import com.shanwillslabbert.fraud_rules_engine.domain.model.Transaction;
import com.shanwillslabbert.fraud_rules_engine.domain.services.TransactionHistoryService;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

public class InMemoryTransactionHistoryService implements TransactionHistoryService {

    private final Map<Long, List<Transaction>> store = new HashMap<>();

    @Override
    public Transaction add(Transaction tx, boolean isFraud, String triggeredRules) {
        Transaction finalTx = new Transaction(
                null,
                tx.accountId(),
                tx.recipientAccountId(),
                tx.cardId(),
                tx.timestamp(),
                tx.amount(),
                tx.transactionType(),
                tx.channel(),
                tx.locationCountry(),
                tx.locationCity(),
                tx.ipAddress(),
                tx.deviceId(),
                tx.cardBin(),
                isFraud,
                triggeredRules
        );

        // Store the finalized transaction
        store.computeIfAbsent(tx.accountId(), id -> new ArrayList<>()).add(finalTx);

        return finalTx;
    }

    @Override
    public BigDecimal sumForCurrentMonth(Long accountId) {
        var now = LocalDateTime.now();
        Optional<BigDecimal> sum = store.getOrDefault(accountId, List.of()).stream()
                .filter(tx -> tx.timestamp().getMonth() == now.getMonth() && tx.timestamp().getYear() == now.getYear())
                .map(Transaction::amount)
                .reduce(BigDecimal::add);

        return sum.orElse(BigDecimal.ZERO);
    }

    @Override
    public Optional<Transaction> findMostRecentTransaction(Long accountId) {
        return store.getOrDefault(accountId, List.of()).stream()
                .max(Comparator.comparing(Transaction::timestamp));
    }

    @Override
    public int countTransactionsWithin(Long accountId, int timeframeMinutes) {
        LocalDateTime cutoff = LocalDateTime.now().minusMinutes(timeframeMinutes);

        return (int) store.getOrDefault(accountId, List.of()).stream()
                .filter(tx -> tx.timestamp().isAfter(cutoff))
                .count();
    }

    @Override
    public int countTransactions(Long accountId, int timeframeMinutes, TransactionType type) {
        LocalDateTime cutoff = LocalDateTime.now().minusMinutes(timeframeMinutes);

        return (int) store.getOrDefault(accountId, List.of()).stream()
                .filter(tx -> tx.transactionType() == type)
                .filter(tx -> tx.timestamp().isAfter(cutoff))
                .count();
    }

    @Override
    public List<Transaction> getTransactionsInWindow(Long accountId, int timeframeMinutes) {
        LocalDateTime cutoff = LocalDateTime.now().minusMinutes(timeframeMinutes);

        return store.getOrDefault(accountId, List.of()).stream()
                .filter(tx -> tx.timestamp().isAfter(cutoff))
                .toList();
    }

    @Override
    public int countAmountAbove(Long accountId, BigDecimal thresholdAmount) {
        return (int) store.getOrDefault(accountId, List.of()).stream()
                .filter(tx -> tx.amount().compareTo(thresholdAmount) > 0)
                .count();
    }

    /**
     * Test-specific method to clear the in-memory store.
     */
    public void clear() {
        this.store.clear();
    }
}
