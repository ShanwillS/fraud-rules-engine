package com.shanwillslabbert.fraud_rules_engine.domain.rules.impl;

import com.shanwillslabbert.fraud_rules_engine.domain.enums.RuleType;
import com.shanwillslabbert.fraud_rules_engine.domain.model.Transaction;
import com.shanwillslabbert.fraud_rules_engine.domain.rules.FraudRule;
import com.shanwillslabbert.fraud_rules_engine.domain.rules.RuleResult;
import com.shanwillslabbert.fraud_rules_engine.domain.services.TransactionHistoryService;

public class VelocityRule implements FraudRule {

    private final int maxTransactions;
    private final int minutes;
    private final TransactionHistoryService historyService;

    public VelocityRule(TransactionHistoryService historyService, int maxTransactions, int minutes) {
        this.historyService = historyService;
        this.maxTransactions = maxTransactions;
        this.minutes = minutes;
    }

    @Override
    public RuleType type() { return RuleType.VELOCITY; }

    @Override
    public RuleResult apply(Transaction tx, String rulesetName) {
        int count = historyService.countTransactions(
                tx.accountId(),
                minutes,
                tx.transactionType()
        );

        if (count > maxTransactions) {
            return RuleResult.fail(
                    rulesetName,
                    type().name(),
                    "Velocity exceeded: " + count + " in " + minutes + " minutes"
            );
        }

        return RuleResult.pass(rulesetName);
    }
}
