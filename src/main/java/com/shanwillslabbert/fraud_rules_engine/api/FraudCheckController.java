package com.shanwillslabbert.fraud_rules_engine.api;

import com.shanwillslabbert.fraud_rules_engine.application.usecase.ProcessTransactionUseCase;
import com.shanwillslabbert.fraud_rules_engine.dto.FraudCheckRequest;
import com.shanwillslabbert.fraud_rules_engine.dto.FraudCheckResponse;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/fraud")
public class FraudCheckController {

    private final ProcessTransactionUseCase processTransactionUseCase;

    public FraudCheckController(ProcessTransactionUseCase processTransactionUseCase) {
        this.processTransactionUseCase = processTransactionUseCase;
    }

    @PostMapping("/check")
    public FraudCheckResponse check(@RequestBody FraudCheckRequest req) {

        return processTransactionUseCase.execute(req);
    }
}
