package com.iitrack.algorithms;

import com.iitrack.model.Item;

/** Keyword matching for the Search screen. */
public final class KeywordSearch {
    private KeywordSearch() {}

    /** True if the keyword appears in the item's name, place, category or details (ignores case). Blank matches all. */
    public static boolean matches(Item item, String keyword) {
        if (keyword == null || keyword.isBlank()) return true;
        String text = item.title + " " + item.location + " " + item.category + " " + item.description;
        return text.toLowerCase().contains(keyword.trim().toLowerCase());
    }
}
