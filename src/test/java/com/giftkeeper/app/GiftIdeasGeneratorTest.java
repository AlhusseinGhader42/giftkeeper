package com.giftkeeper.app;

import com.giftkeeper.port.SuggestionCatalogPort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GiftIdeasGeneratorTest {

    @Test
    void generator_callsCatalog_withCleanedKeywords() {
        SuggestionCatalogPort catalog = mock(SuggestionCatalogPort.class);
        when(catalog.suggestForKeywords(List.of("coffee", "tech"), 3))
                .thenReturn(List.of("Coffee grinder", "Smart mug", "Bluetooth speaker"));

        GiftIdeasGenerator gen = new GiftIdeasGenerator(catalog);

        List<String> result = gen.generate(java.util.Arrays.asList(" Coffee ", "", null, "TECH"), 3);

        assertEquals(3, result.size());
        verify(catalog, times(1)).suggestForKeywords(List.of("coffee", "tech"), 3);
    }

    @Test
    void generator_rejectsNonPositiveLimit() {
        SuggestionCatalogPort catalog = mock(SuggestionCatalogPort.class);
        GiftIdeasGenerator gen = new GiftIdeasGenerator(catalog);

        assertThrows(IllegalArgumentException.class, () -> gen.generate(List.of("a"), 0));
    }
}
