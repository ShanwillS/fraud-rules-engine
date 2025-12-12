package com.shanwillslabbert.fraud_rules_engine.domain.services;

public interface FraudEventAuditService {

    /**
     * Records a triggered fraud event that should be reviewed or sent downstream.
     * @param transactionId The ID of the transaction that triggered the event (required for FK).
     * @param eventType A description of the event (e.g., "TRANSACTION_BLOCKED", "HIGH_VELOCITY_ALERT").
     * @param triggeredRules The list of rules that caused the event.
     */
    void logFraudEvent(Long transactionId, String eventType, String triggeredRules);
}