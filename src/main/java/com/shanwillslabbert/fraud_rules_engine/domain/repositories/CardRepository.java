package com.shanwillslabbert.fraud_rules_engine.domain.repositories;

import com.shanwillslabbert.fraud_rules_engine.domain.enums.CardStatus;
import com.shanwillslabbert.fraud_rules_engine.domain.model.Card;
import java.util.Optional;

// This interface is the domain's contract with card persistence
public interface CardRepository {

    Optional<Card> findById(Long id);
    void updateStatus(Long cardId, CardStatus status);

    Card save(Card card);
}