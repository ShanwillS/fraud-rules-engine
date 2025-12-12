package com.shanwillslabbert.fraud_rules_engine.domain.rules;

import com.shanwillslabbert.fraud_rules_engine.domain.enums.RuleType;
import com.shanwillslabbert.fraud_rules_engine.domain.model.Transaction;

public interface FraudRule {
    RuleResult apply(Transaction tx, String rulesetName);
    RuleType type();
    default String name() { return this.getClass().getSimpleName(); }
}

