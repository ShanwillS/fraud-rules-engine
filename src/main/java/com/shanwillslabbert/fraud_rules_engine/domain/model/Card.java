package com.shanwillslabbert.fraud_rules_engine.domain.model;

import com.shanwillslabbert.fraud_rules_engine.domain.enums.CardStatus;

import java.time.LocalDateTime;

public record Card(
        Long id,
        Long accountId,
        CardStatus status,
        LocalDateTime createdAt
) {
    public boolean isBlockedOrExpired() {
        return status == CardStatus.BLOCKED || status == CardStatus.EXPIRED;
    }
}