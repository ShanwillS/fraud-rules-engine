package com.shanwillslabbert.fraud_rules_engine.domain.enums;

public enum RuleType {
    CARD_WHITELIST,
    CARD_BLOCKLIST,
    VELOCITY,
    ESCALATING_AMOUNT,
    AMOUNT_DEVIATION,
    BIN_BLOCKLIST,
    BIN_WHITELIST
}
