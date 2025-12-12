package com.shanwillslabbert.fraud_rules_engine.domain.services;

public interface CardDataService {

    boolean isWhitelistedBin(String bin);

    boolean isBlockedBin(String bin);

    boolean isCardBlocked(Long cardId);
}
