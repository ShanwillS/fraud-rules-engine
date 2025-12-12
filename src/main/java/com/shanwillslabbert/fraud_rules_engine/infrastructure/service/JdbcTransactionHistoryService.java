package com.shanwillslabbert.fraud_rules_engine.infrastructure.service;

import com.shanwillslabbert.fraud_rules_engine.domain.enums.TransactionType;
import com.shanwillslabbert.fraud_rules_engine.domain.model.Transaction;
import com.shanwillslabbert.fraud_rules_engine.domain.repositories.TransactionRepository;
import com.shanwillslabbert.fraud_rules_engine.domain.services.TransactionHistoryService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class JdbcTransactionHistoryService implements TransactionHistoryService {

    private final TransactionRepository transactionRepository;

    public JdbcTransactionHistoryService(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    /**
     * Stores the transaction history. This is the implementation of the add()
     * method that calls the infrastructure save() method.
     */
    @Override
    public Transaction add(Transaction tx, boolean isFraud, String triggeredRules) {
        transactionRepository.save(tx, isFraud, triggeredRules);
        return tx;
    }

    @Override
    public BigDecimal sumForCurrentMonth(Long accountId) {
        return transactionRepository.sumForCurrentMonthBigDecimal(accountId);
    }

    @Override
    public Optional<Transaction> findMostRecentTransaction(Long accountId) {
        return transactionRepository.findMostRecent(accountId);
    }

    // Count all transactions (all types)
    @Override
    public int countTransactionsWithin(Long accountId, int timeframeMinutes) {
        LocalDateTime cutoff = LocalDateTime.now().minusMinutes(timeframeMinutes);
        return transactionRepository.countInWindow(accountId, cutoff);
    }

    // Count by type and timeframe (used by VelocityRule)
    @Override
    public int countTransactions(Long accountId, int timeframeMinutes, TransactionType type) {
        LocalDateTime cutoff = LocalDateTime.now().minusMinutes(timeframeMinutes);
        return transactionRepository.countInWindowByType(accountId, cutoff, type);
    }

    // Retrieve all transactions for the account in timeframe
    @Override
    public List<Transaction> getTransactionsInWindow(Long accountId, int timeframeMinutes) {
        LocalDateTime cutoff = LocalDateTime.now().minusMinutes(timeframeMinutes);
        return transactionRepository.findInTimeWindow(accountId, cutoff);
    }

    // Count amounts above threshold
    @Override
    public int countAmountAbove(Long accountId, BigDecimal thresholdAmount) {
        return transactionRepository.countAmountAbove(accountId, thresholdAmount);
    }
}