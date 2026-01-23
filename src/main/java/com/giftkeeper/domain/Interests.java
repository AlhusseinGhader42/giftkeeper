package com.giftkeeper.domain;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;

public final class Interests {

    private Interests() {
    }

    public static Set<String> normalize(Set<String> raw) {
        if (raw == null)
            return Collections.emptySet();

        Set<String> out = new LinkedHashSet<>();
        for (String s : raw) {
            if (s == null)
                continue;
            String n = s.trim().toLowerCase(Locale.ROOT);
            if (!n.isEmpty())
                out.add(n);
        }
        return Collections.unmodifiableSet(out);
    }

    public static Set<String> normalize(String... raw) {
        Objects.requireNonNull(raw, "raw interests must not be null");
        Set<String> set = new LinkedHashSet<>();
        for (String s : raw)
            set.add(s);
        return normalize(set);
    }
}
