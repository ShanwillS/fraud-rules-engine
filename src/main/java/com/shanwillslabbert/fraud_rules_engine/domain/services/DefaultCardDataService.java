package com.shanwillslabbert.fraud_rules_engine.domain.services;

import com.shanwillslabbert.fraud_rules_engine.domain.enums.CardStatus;
import com.shanwillslabbert.fraud_rules_engine.domain.model.Card;
import com.shanwillslabbert.fraud_rules_engine.domain.repositories.BinListRepository;
import com.shanwillslabbert.fraud_rules_engine.domain.repositories.CardRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.Set;

@Service
public class DefaultCardDataService implements CardDataService {

    private final CardRepository cardRepository;
    private final BinListRepository binListRepository;

    public DefaultCardDataService(CardRepository cardRepository,
                                  BinListRepository binListRepository) {
        this.cardRepository = cardRepository;
        this.binListRepository = binListRepository;
    }

    // --- CardDataService Interface Methods ---

    @Override
    public boolean isWhitelistedBin(String bin) {
        Set<String> whitelistedBins = binListRepository.getWhitelistedBins();
        return whitelistedBins.contains(bin);
    }

    @Override
    public boolean isBlockedBin(String bin) {
        Set<String> blockedBins = binListRepository.getBlockedBins();
        return blockedBins.contains(bin);
    }

    @Override
    public boolean isCardBlocked(Long cardId) {
        Optional<Card> cardOpt = cardRepository.findById(cardId);
        return cardOpt.isPresent() && cardOpt.get().status() == CardStatus.BLOCKED;
    }
}