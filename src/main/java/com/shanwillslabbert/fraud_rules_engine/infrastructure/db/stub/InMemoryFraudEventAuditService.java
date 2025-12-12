package com.shanwillslabbert.fraud_rules_engine.infrastructure.db.stub;

import com.shanwillslabbert.fraud_rules_engine.domain.services.FraudEventAuditService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class InMemoryFraudEventAuditService implements FraudEventAuditService {

    private static final Logger log = LoggerFactory.getLogger(InMemoryFraudEventAuditService.class);

    @Override
    public void logFraudEvent(Long transactionId, String eventType, String triggeredRules) {
        // In a real application, this would dispatch to a message queue (Kafka/RabbitMQ)
        // or write to the fraud_event_audit table (if using JDBC/JPA).

        log.warn("[FRAUD EVENT] Triggered for TX ID: {} | Event Type: {} | Rules: {}",
                transactionId, eventType, triggeredRules);
    }
}