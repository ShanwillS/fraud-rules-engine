package com.shanwillslabbert.fraud_rules_engine.infrastructure.jdbc;

import com.shanwillslabbert.fraud_rules_engine.domain.enums.CardStatus;
import com.shanwillslabbert.fraud_rules_engine.domain.model.Card;
import com.shanwillslabbert.fraud_rules_engine.domain.repositories.CardRepository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class JdbcCardRepository implements CardRepository {

    private final JdbcTemplate jdbc;

    private final RowMapper<Card> cardRowMapper = (rs, rowNum) -> new Card(
            rs.getLong("id"),
            rs.getLong("account_id"),
            CardStatus.valueOf(rs.getString("status")),
            rs.getTimestamp("created_at").toLocalDateTime()
    );

    public JdbcCardRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public Optional<Card> findById(Long id) {
        String sql = "SELECT * FROM card WHERE id = ?";
        return jdbc.query(sql, cardRowMapper, id).stream().findFirst();
    }

    @Override
    public void updateStatus(Long cardId, CardStatus status) {
        String sql = "UPDATE card SET status = ? WHERE id = ?";
        jdbc.update(sql, status.name(), cardId);
    }

    @Override
    public Card save(Card card) {
        throw new UnsupportedOperationException("Card saving is not fully implemented for this demo.");
    }
}