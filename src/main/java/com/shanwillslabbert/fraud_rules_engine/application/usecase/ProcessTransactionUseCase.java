package com.shanwillslabbert.fraud_rules_engine.application.usecase;

import com.shanwillslabbert.fraud_rules_engine.application.TransactionFactory;
import com.shanwillslabbert.fraud_rules_engine.domain.model.Transaction;
import com.shanwillslabbert.fraud_rules_engine.domain.rules.RuleResult;
import com.shanwillslabbert.fraud_rules_engine.domain.services.FraudEventAuditService;
import com.shanwillslabbert.fraud_rules_engine.domain.services.RuleEngine;
import com.shanwillslabbert.fraud_rules_engine.domain.services.TransactionHistoryService;
import com.shanwillslabbert.fraud_rules_engine.dto.FraudCheckRequest;
import com.shanwillslabbert.fraud_rules_engine.dto.FraudCheckResponse;
import org.springframework.stereotype.Service;

@Service
public class ProcessTransactionUseCase {

    private final RuleEngine ruleEngine;
    private final TransactionHistoryService historyService;
    private final FraudEventAuditService fraudEventAuditService;

    public ProcessTransactionUseCase(RuleEngine ruleEngine,
                                     TransactionHistoryService historyService,
                                     FraudEventAuditService fraudEventAuditService) {
        this.ruleEngine = ruleEngine;
        this.historyService = historyService;
        this.fraudEventAuditService = fraudEventAuditService;
    }

    public FraudCheckResponse execute(FraudCheckRequest request) {

        // 1. DTO -> Domain Model
        Transaction incomingTx = TransactionFactory.createNewTransaction(request);

        // 2. Rule Evaluation
        RuleResult result = ruleEngine.evaluate(incomingTx);

        boolean isFraud = !result.passed();
        String rulesTriggered = isFraud ? result.triggeredRule() : null;

        // 3. Save to History with Fraud Flag (returns the saved record with its ID)
        Transaction savedTx = historyService.add(incomingTx, isFraud, rulesTriggered);

        // 4. REVIEW EVENT DISPATCH
        if (isFraud) {
            // Only log the event if the transaction failed the rules
            fraudEventAuditService.logFraudEvent(
                    savedTx.id(),
                    "TRANSACTION_BLOCKED_BY_RULES", // Could consider enum
                    rulesTriggered
            );
        }

        return new FraudCheckResponse(result.passed(), result.rulesetName(), result.reason());
    }
}