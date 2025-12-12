package com.shanwillslabbert.fraud_rules_engine.domain.rules;

import com.shanwillslabbert.fraud_rules_engine.domain.enums.TransactionType;
import com.shanwillslabbert.fraud_rules_engine.domain.model.Transaction;
import java.util.List;

public interface Ruleset {
    List<FraudRule> getActiveRules();
    TransactionType appliesTo();
    String name();
    RuleResult evaluate(Transaction tx);
}
