package com.shanwillslabbert.fraud_rules_engine.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.shanwillslabbert.fraud_rules_engine.domain.enums.TransactionType;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record FraudCheckRequest(
        Long accountId,
        Long recipientAccountId,
        Long cardId,
        BigDecimal amount,
        TransactionType transactionType,
        String channel,
        String country,
        String city,
        String ip,
        String deviceId,
        String cardBin,

        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss.SSSX")
        OffsetDateTime timestamp
) {
}