package com.shanwillslabbert.fraud_rules_engine.domain.rules.impl;

import com.shanwillslabbert.fraud_rules_engine.domain.enums.RuleType;
import com.shanwillslabbert.fraud_rules_engine.domain.model.Transaction;
import com.shanwillslabbert.fraud_rules_engine.domain.rules.FraudRule;
import com.shanwillslabbert.fraud_rules_engine.domain.rules.RuleResult;
import com.shanwillslabbert.fraud_rules_engine.domain.services.TransactionHistoryService;

import java.util.List;

public class EscalatingAmountRule implements FraudRule {

    private final TransactionHistoryService historyService;
    private final int windowMinutes;
    private final int escalationThreshold;

    public EscalatingAmountRule(TransactionHistoryService historyService,
                                int windowMinutes,
                                int escalationThreshold) {
        this.historyService = historyService;
        this.windowMinutes = windowMinutes;
        this.escalationThreshold = escalationThreshold;
    }

    @Override
    public RuleType type() { return RuleType.ESCALATING_AMOUNT; }

    @Override
    public RuleResult apply(Transaction tx, String rulesetName) {
        List<Transaction> history = historyService.getTransactionsInWindow(
                tx.accountId(),
                windowMinutes
        );

        long escalations = history.stream()
                .filter(h -> h.amount().compareTo(tx.amount()) < 0)
                .count();

        if (escalations >= escalationThreshold) {
            return RuleResult.fail(rulesetName,
                    type().name(),
                    "Escalating amount pattern detected (" + escalations + " escalations)"
            );
        }

        return RuleResult.pass(rulesetName);
    }
}
