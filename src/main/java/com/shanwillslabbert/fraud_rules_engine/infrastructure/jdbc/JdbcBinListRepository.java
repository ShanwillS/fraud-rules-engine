package com.shanwillslabbert.fraud_rules_engine.infrastructure.jdbc;

import com.shanwillslabbert.fraud_rules_engine.domain.repositories.BinListRepository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Repository
public class JdbcBinListRepository implements BinListRepository {

    private final JdbcTemplate jdbc;

    public JdbcBinListRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public Set<String> getWhitelistedBins() {
        String sql = "SELECT bin_prefix FROM bin_whitelist";
        // Query for a list of strings and convert to a Set
        List<String> bins = jdbc.queryForList(sql, String.class);
        return new HashSet<>(bins);
    }

    @Override
    public Set<String> getBlockedBins() {
        String sql = "SELECT bin_prefix FROM bin_blocklist";
        // Query for a list of strings and convert to a Set
        List<String> bins = jdbc.queryForList(sql, String.class);
        return new HashSet<>(bins);
    }
}