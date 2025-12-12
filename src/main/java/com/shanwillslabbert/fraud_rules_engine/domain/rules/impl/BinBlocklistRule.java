package com.shanwillslabbert.fraud_rules_engine.domain.rules.impl;

import com.shanwillslabbert.fraud_rules_engine.domain.enums.RuleType;
import com.shanwillslabbert.fraud_rules_engine.domain.model.Transaction;
import com.shanwillslabbert.fraud_rules_engine.domain.rules.FraudRule;
import com.shanwillslabbert.fraud_rules_engine.domain.rules.RuleResult;
import com.shanwillslabbert.fraud_rules_engine.domain.services.CardDataService;

public class BinBlocklistRule implements FraudRule {

    private final CardDataService cardDataService;

    public BinBlocklistRule(CardDataService cardDataService) {
        this.cardDataService = cardDataService;
    }

    @Override
    public RuleType type() { return RuleType.BIN_BLOCKLIST; }

    @Override
    public RuleResult apply(Transaction tx, String rulesetName) {
        if (!tx.isCardTransaction()) return RuleResult.pass(rulesetName);

        String bin = tx.cardBin();

        if (cardDataService.isBlockedBin(bin)) {
            return RuleResult.fail(rulesetName,
                    type().name(),
                    "BIN is globally blocked: " + bin); // Updated reason
        }

        return RuleResult.pass(rulesetName);
    }
}