package com.giftkeeper.app;

import com.giftkeeper.domain.GiftIdea;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

public class WishlistSharingService {

    // نسخة بسيطة أكاديمية: "token" قابل للمشاركة يمثل occasionId
    public String generateShareToken(UUID occasionId) {
        Objects.requireNonNull(occasionId, "occasionId must not be null");
        return "share:" + occasionId;
    }

    public UUID parseShareToken(String token) {
        Objects.requireNonNull(token, "token must not be null");
        if (!token.startsWith("share:"))
            throw new IllegalArgumentException("invalid token");
        return UUID.fromString(token.substring("share:".length()));
    }

    public String renderWishlistText(List<GiftIdea> ideas) {
        Objects.requireNonNull(ideas, "ideas must not be null");
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < ideas.size(); i++) {
            GiftIdea g = ideas.get(i);
            sb.append(i + 1).append(". ").append(g.title())
                    .append(" (").append(g.status()).append(")")
                    .append(" ~ ").append(g.estimatedCost())
                    .append("\n");
        }
        return sb.toString();
    }
}
