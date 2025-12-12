package com.shanwillslabbert.fraud_rules_engine.infrastructure.persistence;

import com.shanwillslabbert.fraud_rules_engine.domain.enums.TransactionType;
import com.shanwillslabbert.fraud_rules_engine.domain.model.Transaction;
import org.springframework.jdbc.core.RowMapper;

import java.sql.ResultSet;
import java.sql.SQLException;

public class TransactionRowMapper implements RowMapper<Transaction> {

    @Override
    public Transaction mapRow(ResultSet rs, int rowNum) throws SQLException {

        Long cardId = rs.getLong("card_id");
        if (rs.wasNull()) {
            cardId = null;
        }

        return new Transaction(
                rs.getLong("id"),
                rs.getLong("account_id"),
                cardId,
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
    }
}