package com.shanwillslabbert.fraud_rules_engine.domain.repositories;

import java.util.Set;

/**
 * Repository interface for retrieving dynamic BIN white and block lists.
 */
public interface BinListRepository {

    /**
     * Retrieves the set of whitelisted BIN prefixes.
     */
    Set<String> getWhitelistedBins();

    /**
     * Retrieves the set of blocked BIN prefixes.
     */
    Set<String> getBlockedBins();
}