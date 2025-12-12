package com.shanwillslabbert.fraud_rules_engine.infrastructure.jdbc;

import com.shanwillslabbert.fraud_rules_engine.domain.enums.TransactionType;
import com.shanwillslabbert.fraud_rules_engine.domain.model.Transaction;
import com.shanwillslabbert.fraud_rules_engine.domain.repositories.TransactionRepository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import java.util.Optional;

@Repository
public class JdbcTransactionRepository implements TransactionRepository {

    private final JdbcTemplate jdbc;

    // Define the RowMapper once for reuse across all retrieval methods
    private final RowMapper<Transaction> transactionRowMapper = (rs, rowNum) -> new Transaction(
            rs.getLong("id"),
            rs.getLong("account_id"),
            rs.getLong("card_id"),
            rs.getLong("recipient_account_id"),
            rs.getTimestamp("timestamp").toLocalDateTime(),
            rs.getBigDecimal("amount"),
            TransactionType.valueOf(rs.getString("transaction_type")),
            rs.getString("channel"),
            rs.getString("location_country"),
            rs.getString("location_city"),
            rs.getString("ip_address"),
            rs.getString("device_id"),
            rs.getString("card_bin"),
            rs.getBoolean("is_fraud"),
            rs.getString("triggered_rules")
    );

    public JdbcTransactionRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    // --- C.R.U.D. / SAVE ---
    @Override
    public void save(Transaction tx, boolean isFraud, String triggeredRules) {
        String sql = """
            INSERT INTO transactions (
                account_id, card_id, recipient_account_id, timestamp, amount, transaction_type, 
                channel, location_country, location_city, ip_address, device_id, card_bin, 
                is_fraud, triggered_rules
            ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
        """;

        jdbc.update(sql,
                tx.accountId(),
                tx.cardId(),
                tx.recipientAccountId(),
                Timestamp.valueOf(tx.timestamp()),
                tx.amount(),
                tx.transactionType().name(),
                tx.channel(),
                tx.locationCountry(),
                tx.locationCity(),
                tx.ipAddress(),
                tx.deviceId(),
                tx.cardBin(),
                isFraud,
                triggeredRules
        );
    }

    // --- API RETRIEVAL ---
    @Override
    public List<Transaction> findAll() {
        String sql = "SELECT * FROM transactions ORDER BY timestamp DESC";
        return jdbc.query(sql, transactionRowMapper);
    }

    // --- HISTORY / VELOCITY QUERIES ---

    @Override
    public Optional<Transaction> findMostRecent(Long accountId) {
        String sql = "SELECT * FROM transactions WHERE account_id = ? ORDER BY timestamp DESC LIMIT 1";
        return jdbc.query(sql, transactionRowMapper, accountId).stream().findFirst();
    }

    @Override
    public BigDecimal sumForCurrentMonthBigDecimal(Long accountId) {
        LocalDateTime startOfMonth = LocalDateTime.now().with(TemporalAdjusters.firstDayOfMonth()).withHour(0).withMinute(0).withSecond(0).withNano(0);
        String sql = "SELECT COALESCE(SUM(amount), 0) FROM transactions WHERE account_id = ? AND timestamp >= ?";

        return jdbc.queryForObject(
                sql,
                BigDecimal.class,
                accountId,
                Timestamp.valueOf(startOfMonth)
        );
    }

    @Deprecated
    @Override
    public long sumForCurrentMonth(Long accountId) {
        return 0;
    }

    @Override
    public Optional<BigDecimal> averageAmount(Long accountId) {
        String sql = "SELECT AVG(amount) FROM transactions WHERE account_id = ?";
        return Optional.ofNullable(
                jdbc.queryForObject(sql, BigDecimal.class, accountId)
        );
    }

    // --- TIME WINDOW RETRIEVAL (Used by EscalatingAmountRule) ---
    @Override
    public List<Transaction> findInTimeWindow(Long accountId, LocalDateTime cutoff) {
        String sql = """
            SELECT * FROM transactions 
            WHERE account_id = ? 
            AND timestamp >= ?
            ORDER BY timestamp ASC
        """;

        return jdbc.query(sql, transactionRowMapper, accountId, Timestamp.valueOf(cutoff));
    }

    // --- COUNT QUERIES (Used by VelocityRule) ---

    @Override
    public int countInWindow(Long accountId, LocalDateTime cutoff) {
        String sql = "SELECT COUNT(*) FROM transactions WHERE account_id = ? AND timestamp >= ?";
        // Use queryForObject for a single integer result
        Integer count = jdbc.queryForObject(sql, Integer.class, accountId, Timestamp.valueOf(cutoff));
        return (count != null) ? count : 0;
    }

    @Override
    public int countInWindowByType(Long accountId, LocalDateTime cutoff, TransactionType type) {
        String sql = "SELECT COUNT(*) FROM transactions WHERE account_id = ? AND timestamp >= ? AND transaction_type = ?";

        Integer count = jdbc.queryForObject(
                sql,
                Integer.class,
                accountId,
                Timestamp.valueOf(cutoff),
                type.name()
        );
        return (count != null) ? count : 0;
    }

    @Override
    public int countAmountAbove(Long accountId, BigDecimal threshold) {
        String sql = "SELECT COUNT(*) FROM transactions WHERE account_id = ? AND amount > ?";
        Integer count = jdbc.queryForObject(sql, Integer.class, accountId, threshold);
        return (count != null) ? count : 0;
    }
}