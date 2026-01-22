package com.giftkeeper.app;

import com.giftkeeper.port.SuggestionCatalogPort;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class GiftIdeasGenerator {

    private final SuggestionCatalogPort catalog;

    public GiftIdeasGenerator(SuggestionCatalogPort catalog) {
        this.catalog = Objects.requireNonNull(catalog, "catalog must not be null");
    }

    public List<String> generate(List<String> keywords, int limit) {
        Objects.requireNonNull(keywords, "keywords must not be null");
        if (limit <= 0)
            throw new IllegalArgumentException("limit must be > 0");

        List<String> cleaned = new ArrayList<>();
        for (String k : keywords) {
            if (k != null && !k.trim().isEmpty())
                cleaned.add(k.trim().toLowerCase());
        }
        return catalog.suggestForKeywords(cleaned, limit);
    }
}
