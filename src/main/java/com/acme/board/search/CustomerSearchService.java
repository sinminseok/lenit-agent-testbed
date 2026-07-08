package com.acme.board.search;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import java.time.Duration;
import java.util.List;
import java.util.Map;

@Service
public class CustomerSearchService {

    private final JdbcTemplate jdbc;
    // Cache recent search results for 30s — dashboard fires the same query on every keystroke
    private final Cache<String, List<Map<String, Object>>> recent =
            Caffeine.newBuilder().maximumSize(2_000).expireAfterWrite(Duration.ofSeconds(30)).build();

    public CustomerSearchService(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<Map<String, Object>> search(String orgId, String keyword) {
        String key = orgId + "|" + keyword.toLowerCase();
        return recent.get(key, k -> jdbc.queryForList("""
                SELECT id, name, email
                FROM customers
                WHERE org_id = ?::uuid
                  AND name % ?              -- pg_trgm similarity operator, uses GIN index
                ORDER BY similarity(name, ?) DESC
                LIMIT 20
                """, orgId, keyword, keyword));
    }
}
