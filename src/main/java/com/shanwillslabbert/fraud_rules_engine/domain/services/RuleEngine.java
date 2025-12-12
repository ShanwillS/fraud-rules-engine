package com.shanwillslabbert.fraud_rules_engine.domain.services;

import com.shanwillslabbert.fraud_rules_engine.domain.enums.TransactionType;
import com.shanwillslabbert.fraud_rules_engine.domain.model.Transaction;
import com.shanwillslabbert.fraud_rules_engine.domain.repositories.TransactionRepository;
import com.shanwillslabbert.fraud_rules_engine.domain.rules.RuleResult;
import com.shanwillslabbert.fraud_rules_engine.domain.rules.Ruleset;

import java.util.Map;
import java.util.Objects;

public class RuleEngine {
    private final Map<TransactionType, Ruleset> rulesets;
    private final Ruleset defaultRuleset;
    private final TransactionRepository transactionRepository;

    public RuleEngine(Map<TransactionType, Ruleset> rulesets,
                      Ruleset defaultRuleset,
                      TransactionRepository transactionRepository) {
        this.rulesets = Objects.requireNonNull(rulesets);
        this.defaultRuleset = Objects.requireNonNull(defaultRuleset);
        this.transactionRepository = Objects.requireNonNull(transactionRepository);
    }

    /**
     * Evaluate transaction against the ruleset, then saves the transaction and its fraud assessment result.
     */
    public RuleResult evaluate(Transaction tx) {
        Ruleset rs = rulesets.getOrDefault(tx.transactionType(), defaultRuleset);

        // 1. EVALUATE
        RuleResult result = rs.evaluate(tx);

        // 2. PERSIST THE AUDIT RESULT
        boolean isFraud = !result.passed();

        // Save the original transaction data PLUS the fraud decision (isFraud) and the trigger (triggeredRules)
        transactionRepository.save(tx, isFraud, result.triggeredRule());

        return result;
    }
}