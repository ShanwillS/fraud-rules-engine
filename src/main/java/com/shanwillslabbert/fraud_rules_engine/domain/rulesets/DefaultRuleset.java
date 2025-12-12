package com.shanwillslabbert.fraud_rules_engine.domain.rulesets;

import com.shanwillslabbert.fraud_rules_engine.domain.enums.TransactionType;
import com.shanwillslabbert.fraud_rules_engine.domain.model.Transaction;
import com.shanwillslabbert.fraud_rules_engine.domain.rules.FraudRule;
import com.shanwillslabbert.fraud_rules_engine.domain.rules.RuleResult;
import com.shanwillslabbert.fraud_rules_engine.domain.rules.Ruleset;

import java.util.List;

public class DefaultRuleset implements Ruleset {

    private final List<FraudRule> rules;

    public DefaultRuleset(List<FraudRule> rules) {
        this.rules = rules;
    }

    @Override
    public TransactionType appliesTo() {
        return null;
    }

    @Override
    public String name() {
        return this.getClass().getSimpleName();
    }

    @Override
    public List<FraudRule> getActiveRules() {
        return rules;
    }

    @Override
    public RuleResult evaluate(Transaction tx) {
        String currentRulesetName = this.name();

        for (FraudRule rule : rules) {
            RuleResult result = rule.apply(tx, currentRulesetName);

            if (result.stopProcessing() || !result.passed()) {
                return new RuleResult(
                        result.passed(),
                        result.stopProcessing(),
                        currentRulesetName,
                        result.triggeredRule(),
                        result.reason()
                );
            }
        }
        return RuleResult.pass(this.getClass().getSimpleName());
    }
}
