package com.shanwillslabbert.fraud_rules_engine.domain.model;

import com.shanwillslabbert.fraud_rules_engine.domain.enums.TransactionType;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record Transaction(
        Long id,
        Long accountId,
        Long cardId,
        Long recipientAccountId,
        LocalDateTime timestamp,
        BigDecimal amount,
        TransactionType transactionType,
        String channel,
        String locationCountry,
        String locationCity,
        String ipAddress,
        String deviceId,
        String cardBin,
        boolean isFraud,
        String triggeredRules
) {

    public boolean isCardTransaction() {
        return transactionType == TransactionType.CARD;
    }

    public boolean isFraud() {
        return isFraud;
    }

    public String triggeredRules() {
        return triggeredRules;
    }
}