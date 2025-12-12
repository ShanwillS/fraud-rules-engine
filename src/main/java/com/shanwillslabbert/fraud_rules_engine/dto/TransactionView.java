package com.shanwillslabbert.fraud_rules_engine.dto;

import com.shanwillslabbert.fraud_rules_engine.domain.model.Transaction;
import com.shanwillslabbert.fraud_rules_engine.domain.enums.TransactionType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TransactionView(
        Long transactionId,
        Long accountId,
        LocalDateTime timestamp,
        BigDecimal amount,
        TransactionType type,
        Boolean isFraud,
        String triggeredRules
) {
    public static TransactionView from(Transaction transaction) {
        return new TransactionView(
                transaction.id(),
                transaction.accountId(),
                transaction.timestamp(),
                transaction.amount(),
                transaction.transactionType(),
                transaction.isFraud(),
                transaction.triggeredRules()
        );
    }
}