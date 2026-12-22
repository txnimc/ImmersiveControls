package ol1v3.immersivecontrols.model;

import java.util.Locale;

/** A search as typed: every word has to be somewhere in a text, in any order. */
public final class Search {
    public static final Search NONE = new Search("");
    private final String[] words;

    public Search(String typed) {
        String text = normal(typed).trim();
        words = text.isEmpty() ? new String[0] : text.split("\\s+");
    }

    public boolean empty() {
        return words.length == 0;
    }

    /** {@code text} has gone through {@link #normal}. */
    public boolean matches(String text) {
        for (String word : words) if (!text.contains(word)) return false;
        return true;
    }

    /** Whether the search is exactly this one word: "g" is the key G, not everything with a g in it. */
    public boolean is(String text) {
        return words.length == 1 && words[0].equals(text);
    }

    public static String normal(String text) {
        return text.toLowerCase(Locale.ROOT);
    }
}
