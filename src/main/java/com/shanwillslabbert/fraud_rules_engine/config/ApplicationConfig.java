package com.shanwillslabbert.fraud_rules_engine.config;

import com.shanwillslabbert.fraud_rules_engine.domain.enums.RuleType;
import com.shanwillslabbert.fraud_rules_engine.domain.enums.TransactionType;
import com.shanwillslabbert.fraud_rules_engine.domain.repositories.BinListRepository;
import com.shanwillslabbert.fraud_rules_engine.domain.repositories.CardRepository;
import com.shanwillslabbert.fraud_rules_engine.domain.repositories.TransactionRepository;
import com.shanwillslabbert.fraud_rules_engine.domain.rules.FraudRule;
import com.shanwillslabbert.fraud_rules_engine.domain.rules.Ruleset;
import com.shanwillslabbert.fraud_rules_engine.domain.rules.impl.*;
import com.shanwillslabbert.fraud_rules_engine.domain.rulesets.CardRuleset;
import com.shanwillslabbert.fraud_rules_engine.domain.rulesets.DefaultRuleset;
import com.shanwillslabbert.fraud_rules_engine.domain.rulesets.EftRuleset;
import com.shanwillslabbert.fraud_rules_engine.domain.services.CardDataService;
import com.shanwillslabbert.fraud_rules_engine.domain.services.DefaultCardDataService;
import com.shanwillslabbert.fraud_rules_engine.domain.services.RuleEngine;
import com.shanwillslabbert.fraud_rules_engine.domain.services.TransactionHistoryService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Configuration
@Import(com.shanwillslabbert.fraud_rules_engine.infrastructure.config.PersistenceConfig.class)
public class ApplicationConfig {

   // --- Security/Utility Service Beans (Your Custom Services) ---

    // Creates the secure Card Data Service, linking the Repo
    @Bean
    public CardDataService cardDataService(CardRepository cardRepository,
                                           BinListRepository binListRepository) {
        return new DefaultCardDataService(cardRepository, binListRepository);
    }

    // --- Fraud Rule Beans (Detection Logic) ---

    // AmountDeviationRule
    @Bean
    public FraudRule amountDeviationRule(TransactionHistoryService historyService,
                                         @Value("${fraud.rules.amount-deviation.threshold}") BigDecimal threshold,
                                         @Value("${fraud.rules.amount-deviation.repeat-threshold}") int repeat) {
        return new AmountDeviationRule(historyService, threshold, repeat);
    }

    // VelocityRule
    @Bean
    public FraudRule velocityRule(TransactionHistoryService historyService,
                                  @Value("${fraud.rules.velocity.max-tx}") int maxTx,
                                  @Value("${fraud.rules.velocity.window-minutes}") int minutes) {
        return new VelocityRule(historyService, maxTx, minutes);
    }

    // EscalatingAmountRule
    @Bean
    public FraudRule escalatingAmountRule(TransactionHistoryService historyService,
                                          @Value("${fraud.rules.escalating-amount.window-minutes}") int windowMinutes,
                                          @Value("${fraud.rules.escalating-amount.threshold}") int threshold) {
        return new EscalatingAmountRule(historyService, windowMinutes, threshold);
    }

    // BinBlocklistRule
    @Bean
    public FraudRule binBlocklistRule(CardDataService cardDataService) {
        return new BinBlocklistRule(cardDataService);
    }

    // BinWhitelistRule
    @Bean
    public FraudRule binWhitelistRule(CardDataService cardDataService) {
        return new BinWhitelistRule(cardDataService);
    }

    // CardBlocklistRule (Checks specific card status)
    @Bean
    public FraudRule cardBlocklistRule(CardDataService cardDataService) {
        return new CardBlocklistRule(cardDataService);
    }


    // --- Ruleset Beans (Grouping and Execution Order) ---

    @Bean
    public Ruleset cardRuleset(List<FraudRule> rules) {
        // Collects only the card-specific rules in a logical order
        List<FraudRule> cardRules = rules.stream()
                .filter(r -> r.type() == RuleType.BIN_WHITELIST ||
                        r.type() == RuleType.CARD_BLOCKLIST ||
                        r.type() == RuleType.BIN_BLOCKLIST ||
                        r.type() == RuleType.VELOCITY ||
                        r.type() == RuleType.ESCALATING_AMOUNT)
                .toList();

        // Ensure Whitelist runs first and CardBlocklist runs before velocity
        List<FraudRule> orderedCardRules = List.of(
                cardRules.stream().filter(r -> r.type() == RuleType.BIN_WHITELIST).findFirst().orElseThrow(),
                cardRules.stream().filter(r -> r.type() == RuleType.CARD_BLOCKLIST).findFirst().orElseThrow(),
                cardRules.stream().filter(r -> r.type() == RuleType.BIN_BLOCKLIST).findFirst().orElseThrow(),
                cardRules.stream().filter(r -> r.type() == RuleType.VELOCITY).findFirst().orElseThrow(),
                cardRules.stream().filter(r -> r.type() == RuleType.ESCALATING_AMOUNT).findFirst().orElseThrow()
        );

        return new CardRuleset(orderedCardRules);
    }

    @Bean
    public Ruleset eftRuleset(List<FraudRule> rules) {
        List<FraudRule> eftRules = rules.stream()
                .filter(r -> r.type() == RuleType.AMOUNT_DEVIATION ||
                        r.type() == RuleType.ESCALATING_AMOUNT)
                .collect(Collectors.toList());
        return new EftRuleset(eftRules);
    }

    @Bean
    public Ruleset defaultRuleset(List<FraudRule> rules) {
        // Default rules run for transactions that don't match card/EFT type
        List<FraudRule> defaultRules = rules.stream()
                .filter(r -> r.type() == RuleType.AMOUNT_DEVIATION)
                .collect(Collectors.toList());
        return new DefaultRuleset(defaultRules);
    }


    // --- Rule Engine (The Ruleset Router) ---

    @Bean
    public RuleEngine ruleEngine(List<Ruleset> allRulesets, TransactionRepository transactionRepository) {

        // 1. Maps the Rulesets by TransactionType for quick lookup
        Map<TransactionType, Ruleset> rulesetMap = allRulesets.stream()
                .filter(r -> r.appliesTo() != null)
                .collect(Collectors.toMap(Ruleset::appliesTo, r -> r));

        // 2. Finds the default ruleset for fall-through logic
        Ruleset defaultRuleset = allRulesets.stream()
                .filter(r -> r.appliesTo() == null)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Default Ruleset must be configured."));

        // 3. Passes the correct types to the new RuleEngine constructor
        return new RuleEngine(rulesetMap, defaultRuleset, transactionRepository);
    }
}