package com.shanwillslabbert.fraud_rules_engine.domain.rules.impl;

import com.shanwillslabbert.fraud_rules_engine.domain.enums.RuleType;
import com.shanwillslabbert.fraud_rules_engine.domain.model.Transaction;
import com.shanwillslabbert.fraud_rules_engine.domain.rules.FraudRule;
import com.shanwillslabbert.fraud_rules_engine.domain.rules.RuleResult;
import com.shanwillslabbert.fraud_rules_engine.domain.services.CardDataService;

// This rule checks the status of the specific card linked to the transaction.
// It is the primary way to check for status changes like 'BLOCKED' or 'STOLEN'.
public class CardBlocklistRule implements FraudRule {

    private final CardDataService cardDataService;

    public CardBlocklistRule(CardDataService cardDataService) {
        this.cardDataService = cardDataService;
    }

    @Override
    public RuleType type() { return RuleType.CARD_BLOCKLIST; }

    @Override
    public RuleResult apply(Transaction tx, String rulesetName) {
        // Ensure the transaction is card-based and has a card ID (token)
        if (!tx.isCardTransaction() || tx.cardId() == null) {
            return RuleResult.pass(rulesetName);
        }

        Long cardId = tx.cardId();

        // Use the CardDataService to check the status of the specific card.
        if (cardDataService.isCardBlocked(cardId)) {
            return RuleResult.fail(rulesetName,
                    type().name(),
                    "Specific Card ID is blocked or frozen: " + cardId);
        }

        return RuleResult.pass(rulesetName);
    }
}