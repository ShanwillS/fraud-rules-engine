package com.shanwillslabbert.fraud_rules_engine.api;

import com.shanwillslabbert.fraud_rules_engine.domain.repositories.TransactionRepository;
import com.shanwillslabbert.fraud_rules_engine.dto.TransactionView;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    private final TransactionRepository transactionRepository;

    public TransactionController(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    /**
     * Retrieves a list of all historical transactions, including the final fraud decision.
     * Required for audit and reporting as per the brief.
     */
    @GetMapping
    public List<TransactionView> getAllTransactions() {
        return transactionRepository.findAll().stream()
                .map(TransactionView::from)
                .toList();
    }
}