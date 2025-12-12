package com.shanwillslabbert.fraud_rules_engine.domain.rules.impl;

import com.shanwillslabbert.fraud_rules_engine.domain.enums.RuleType;
import com.shanwillslabbert.fraud_rules_engine.domain.model.Transaction;
import com.shanwillslabbert.fraud_rules_engine.domain.rules.FraudRule;
import com.shanwillslabbert.fraud_rules_engine.domain.rules.RuleResult;
import com.shanwillslabbert.fraud_rules_engine.domain.services.TransactionHistoryService;

import java.math.BigDecimal;

public class AmountDeviationRule implements FraudRule {

    private final TransactionHistoryService historyService;
    private final BigDecimal thresholdAmount;
    private final int repeatThreshold;

    public AmountDeviationRule(TransactionHistoryService historyService,
                               BigDecimal thresholdAmount,
                               int repeatThreshold) {
        this.historyService = historyService;
        this.thresholdAmount = thresholdAmount;
        this.repeatThreshold = repeatThreshold;
    }

    @Override
    public RuleType type() { return RuleType.AMOUNT_DEVIATION; }

    @Override
    public RuleResult apply(Transaction tx, String rulesetName) {
        if (tx.amount().compareTo(thresholdAmount) <= 0) return RuleResult.pass(rulesetName);

        int repeats = historyService.countAmountAbove(
                tx.accountId(),
                thresholdAmount
        );

        if (repeats >= repeatThreshold) {
            return RuleResult.fail(
                    rulesetName,
                    type().name(),
                    "Amount deviation threshold breached: " + repeats + " occurrences"
            );
        }

        return RuleResult.pass(rulesetName);
    }
}
