package com.shanwillslabbert.fraud_rules_engine.dto;

import com.shanwillslabbert.fraud_rules_engine.domain.enums.TransactionType;
import com.shanwillslabbert.fraud_rules_engine.domain.rules.Ruleset;

import java.util.List;

public record RulesetView(
        String name,
        TransactionType appliesTo,
        List<RuleView> rules
) {
    public static RulesetView from(Ruleset ruleset) {
        return new RulesetView(
                ruleset.name(),
                ruleset.appliesTo(),
                ruleset.getActiveRules().stream()
                        .map(RuleView::from)
                        .toList()
        );
    }
}
