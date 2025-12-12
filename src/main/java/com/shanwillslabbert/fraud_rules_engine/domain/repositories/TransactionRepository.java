package com.shanwillslabbert.fraud_rules_engine.domain.repositories;

import com.shanwillslabbert.fraud_rules_engine.domain.enums.TransactionType;
import com.shanwillslabbert.fraud_rules_engine.domain.model.Transaction;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

// This interface is the domain's contract with persistence
public interface TransactionRepository {

    // Saves the transaction and its fraud assessment result
    void save(Transaction tx, boolean isFraud, String triggeredRules);

    List<Transaction> findAll();

    // Used by fraud rules (VelocityRule)
    Optional<Transaction> findMostRecent(Long accountId);
    long sumForCurrentMonth(Long accountId);

    BigDecimal sumForCurrentMonthBigDecimal(Long accountId);
    Optional<BigDecimal> averageAmount(Long accountId);

    List<Transaction> findInTimeWindow(Long accountId, LocalDateTime cutoff);
    int countInWindow(Long accountId, LocalDateTime cutoff);
    int countInWindowByType(Long accountId, LocalDateTime cutoff, TransactionType type);
    int countAmountAbove(Long accountId, BigDecimal threshold);
}