package com.shanwillslabbert.fraud_rules_engine.infrastructure.db.stub;

import com.shanwillslabbert.fraud_rules_engine.domain.enums.CardStatus;
import com.shanwillslabbert.fraud_rules_engine.domain.model.Card;
import com.shanwillslabbert.fraud_rules_engine.domain.repositories.CardRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Repository("inMemoryCardRepository")
public class InMemoryCardRepository implements CardRepository {

    // Store: Card ID -> Card object
    private final Map<Long, Card> store = new HashMap<>();
    private long nextId = 1L;

    // Helper method to add data for testing the decryption flow
    public void seed(Card card) {
        store.put(card.id(), card);
    }

    @Override
    public Optional<Card> findById(Long id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public void updateStatus(Long cardId, CardStatus status) {
        store.computeIfPresent(cardId, (id, card) -> {
            // Create a new Card record with the updated status
            return new Card(
                    card.id(),
                    card.accountId(),
                    status,
                    card.createdAt()
            );
        });
    }

    @Override
    public Card save(Card card) {
        // Simple mock save logic
        Long id = (card.id() == null) ? nextId++ : card.id();
        Card savedCard = new Card(
                id,
                card.accountId(),
                card.status() != null ? card.status() : CardStatus.ACTIVE,
                card.createdAt() != null ? card.createdAt() : LocalDateTime.now()
        );
        store.put(id, savedCard);
        return savedCard;
    }
}