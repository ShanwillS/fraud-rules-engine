package com.shanwillslabbert.fraud_rules_engine.domain.rules.impl;

import com.shanwillslabbert.fraud_rules_engine.domain.enums.RuleType;
import com.shanwillslabbert.fraud_rules_engine.domain.model.Transaction;
import com.shanwillslabbert.fraud_rules_engine.domain.rules.FraudRule;
import com.shanwillslabbert.fraud_rules_engine.domain.rules.RuleResult;
import com.shanwillslabbert.fraud_rules_engine.domain.services.CardDataService;

public class BinWhitelistRule implements FraudRule {

    private final CardDataService cardDataService;

    public BinWhitelistRule(CardDataService cardDataService) {
        this.cardDataService = cardDataService;
    }

    @Override
    public RuleType type() { return RuleType.BIN_WHITELIST; }

    @Override
    public RuleResult apply(Transaction tx, String rulesetName) {
        if (!tx.isCardTransaction()) return RuleResult.pass(rulesetName);

        String bin = tx.cardBin();

        if (cardDataService.isWhitelistedBin(bin)) {
            return RuleResult.passAndStop(rulesetName,
                    type().name());
        }

        return RuleResult.pass(rulesetName);
    }
}