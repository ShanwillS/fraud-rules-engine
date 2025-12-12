package com.shanwillslabbert.fraud_rules_engine.application;

import com.shanwillslabbert.fraud_rules_engine.domain.model.Transaction;
import com.shanwillslabbert.fraud_rules_engine.dto.FraudCheckRequest;

import java.time.LocalDateTime;
import java.math.BigDecimal;
import java.util.Optional;

public class TransactionFactory {

    public static Transaction createNewTransaction(FraudCheckRequest request) {

        LocalDateTime domainTime = Optional.ofNullable(request.timestamp())
                .map(odt -> odt.atZoneSameInstant(java.time.ZoneId.systemDefault()).toLocalDateTime())
                .orElse(LocalDateTime.now());

        return new Transaction(
                null,
                request.accountId(),
                request.cardId(),
                request.recipientAccountId(),
                domainTime,
                request.amount() != null ? request.amount() : BigDecimal.ZERO,
                request.transactionType(),
                request.channel(),
                request.country(),
                request.city(),
                request.ip(),
                request.deviceId(),
                request.cardBin(),

                false,
                null
        );
    }
}