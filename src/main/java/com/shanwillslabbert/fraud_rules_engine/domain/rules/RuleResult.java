package com.shanwillslabbert.fraud_rules_engine.domain.rules;

public record RuleResult(
        boolean passed,
        boolean stopProcessing,
        String rulesetName,
        String triggeredRule,
        String reason
) {

    public static RuleResult pass(String rulesetName) {
        return new RuleResult(true, false, rulesetName, null, "Success");
    }

    public static RuleResult passAndStop(String rulesetName, String triggeredRule) {
        return new RuleResult(true, true, rulesetName, triggeredRule, "Whitelisted");
    }

    public static RuleResult fail(String rulesetName, String triggeredRule, String reason) {
        return new RuleResult(false, true, rulesetName, triggeredRule, reason);
    }
}
