package com.giftkeeper.port;

import java.util.List;

public interface SuggestionCatalogPort {
    List<String> suggestForKeywords(List<String> keywords, int limit);
}
