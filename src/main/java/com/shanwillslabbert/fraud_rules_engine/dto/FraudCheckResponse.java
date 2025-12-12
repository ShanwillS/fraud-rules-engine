package com.shanwillslabbert.fraud_rules_engine.dto;

public record FraudCheckResponse(
        boolean passed,
        String ruleSetName,
        String reason
) {}
