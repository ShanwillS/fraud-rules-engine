package com.shanwillslabbert.fraud_rules_engine.infrastructure.config;

import com.shanwillslabbert.fraud_rules_engine.domain.repositories.CardRepository;
import com.shanwillslabbert.fraud_rules_engine.domain.services.FraudEventAuditService;
import com.shanwillslabbert.fraud_rules_engine.infrastructure.db.stub.InMemoryFraudEventAuditService;
import com.shanwillslabbert.fraud_rules_engine.infrastructure.jdbc.JdbcCardRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;

@Configuration
public class PersistenceConfig {

    @Bean
    public CardRepository cardRepository(JdbcTemplate jdbcTemplate) {
        return new JdbcCardRepository(jdbcTemplate);
    }

    @Bean
    public FraudEventAuditService fraudEventAuditService() {
        return new InMemoryFraudEventAuditService();
    }
}