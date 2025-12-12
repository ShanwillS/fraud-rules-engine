package com.shanwillslabbert.fraud_rules_engine.dto;

import com.shanwillslabbert.fraud_rules_engine.domain.rules.FraudRule;
import com.shanwillslabbert.fraud_rules_engine.domain.enums.RuleType;

public record RuleView(
        String name,
        RuleType type
) {
    public static RuleView from(FraudRule rule) {
        return new RuleView(
                rule.getClass().getSimpleName(),
                rule.type()
        );
    }
}