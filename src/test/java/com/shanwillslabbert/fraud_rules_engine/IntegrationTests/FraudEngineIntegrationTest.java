package com.shanwillslabbert.fraud_rules_engine.IntegrationTests;

import com.shanwillslabbert.fraud_rules_engine.application.usecase.ProcessTransactionUseCase;
import com.shanwillslabbert.fraud_rules_engine.domain.enums.RuleType;
import com.shanwillslabbert.fraud_rules_engine.domain.enums.TransactionType;
import com.shanwillslabbert.fraud_rules_engine.domain.model.Transaction;
import com.shanwillslabbert.fraud_rules_engine.domain.services.TransactionHistoryService;
import com.shanwillslabbert.fraud_rules_engine.dto.FraudCheckRequest;
import com.shanwillslabbert.fraud_rules_engine.dto.FraudCheckResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneId;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class FraudEngineIntegrationTest {

    @Autowired
    private ProcessTransactionUseCase useCase;

    @Autowired
    private TransactionHistoryService historyService;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    // Ensure the history service is clear before each test
    @BeforeEach
    void setup() {
        jdbcTemplate.execute("DELETE FROM transactions");
        jdbcTemplate.execute("ALTER TABLE transactions ALTER COLUMN id RESTART WITH 1");
    }

    // --- Helper method for creating clean FraudCheckRequests (Records) ---
    private FraudCheckRequest createRequest(Long accountId, String cardBin, BigDecimal amount, OffsetDateTime timestamp) {
        return new FraudCheckRequest(
                accountId,
                null,
                101L,
                amount,
                TransactionType.CARD,
                "WEB", "RSA", "WC", "1.1.1.1", "device1",
                cardBin,
                timestamp
        );
    }


    /**
     * TEST 1: Check if the BinBlocklistRule triggers correctly.
     */
    @Test
    void testBinBlocklistRuleTrigger() {
        // Arrange: A transaction with a known blocked BIN
        String BLOCKED_BIN = "444444";
        Long ACCOUNT_ID = 100L;

        FraudCheckRequest request = createRequest(
                ACCOUNT_ID,
                BLOCKED_BIN,
                BigDecimal.valueOf(10.00),
                OffsetDateTime.now()
        );

        // Act
        FraudCheckResponse response = useCase.execute(request);

        // Assert 1: Rule Engine Result
        assertFalse(response.passed(), "Transaction should be blocked by BIN rule.");
        assertTrue(response.reason().contains(BLOCKED_BIN), "Reason should mention the blocked BIN.");

        // Assert 2: Consequence (Fraud Flag in History Service)
        Transaction addedTx = historyService.findMostRecentTransaction(ACCOUNT_ID).orElseThrow();

        assertTrue(addedTx.isFraud(), "Transaction history should be flagged as fraud.");
        assertTrue(addedTx.triggeredRules().contains(RuleType.BIN_BLOCKLIST.name()),
                "Triggered rules should include BIN_BLOCKLIST.");
    }


    /**
     * TEST 2: Check if the VelocityRule triggers correctly.
     */
    @Test
    void testVelocityRuleTrigger() {
        // Arrange: Seed 6 transactions for Account 200L within a 5-minute window
        Long ACCOUNT_ID = 200L;
        OffsetDateTime now = OffsetDateTime.now(ZoneId.systemDefault());

        // Configuration is 5 tx max, so we seed 6 historical txs (0 to 5)
        for (int i = 0; i < 6; i++) {

            FraudCheckRequest seedRequest = createRequest(
                    ACCOUNT_ID,
                    "511111",
                    BigDecimal.valueOf(10.00),
                    now.minusMinutes(4).plusSeconds(i)
            );

            // Execute the use case
            useCase.execute(seedRequest);
        }

        // Arrange 2: The 7th (current) transaction, which should exceed the threshold
        FraudCheckRequest request = createRequest(
                ACCOUNT_ID,
                "511111",
                BigDecimal.valueOf(50.00),
                now.plusSeconds(10)
        );

        // Act
        FraudCheckResponse response = useCase.execute(request);

        // Assert 1: Rule Engine Result
        assertFalse(response.passed(), "Transaction should fail the Velocity rule (6 + 1 = 7 > 5).");
        assertTrue(response.reason().contains("Velocity exceeded"), "Reason should indicate velocity failure.");

        // Assert 2: Consequence (Fraud Flag in History Service)
        Transaction addedTx = historyService.findMostRecentTransaction(ACCOUNT_ID).orElseThrow();

        assertTrue(addedTx.isFraud(), "Transaction history should be flagged as fraud.");
        assertTrue(addedTx.triggeredRules().contains(RuleType.VELOCITY.name()),
                "Triggered rules should include VELOCITY.");
    }
}