package com.giftkeeper.domain;

public final class GiftIdea {
    private final Occasion occasion;
    private final String title;
    private final String url;          // nullable
    private final Integer priceCents;  // nullable

    public GiftIdea(Occasion occasion, String title, String url, Integer priceCents) {
        if (occasion == null) throw new IllegalArgumentException("occasion must not be null");

        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("title must not be blank");
        }

        String t = title.trim();

        if (url != null) {
            String u = url.trim();
            if (u.isEmpty()) throw new IllegalArgumentException("url must not be blank when provided");
            if (!(u.startsWith("http://") || u.startsWith("https://"))) {
                throw new IllegalArgumentException("url must start with http:// or https://");
            }
            this.url = u;
        } else {
            this.url = null;
        }

        if (priceCents != null && priceCents < 0) {
            throw new IllegalArgumentException("priceCents must be >= 0");
        }

        this.occasion = occasion;
        this.title = t;
        this.priceCents = priceCents;
    }

    public Occasion occasion() {
        return occasion;
    }

    public String title() {
        return title;
    }

    public String url() {
        return url;
    }

    public Integer priceCents() {
        return priceCents;
    }
}