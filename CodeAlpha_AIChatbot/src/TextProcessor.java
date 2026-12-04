import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.Locale;

/** Basic NLP pipeline: lower-casing, tokenizing, stop-word removal and stemming. */
public class TextProcessor {
    private static final Set<String> STOP_WORDS = Set.of(
            "a", "an", "the", "is", "are", "am", "was", "were", "be", "been", "to", "of", "in", "on", "at",
            "for", "and", "or", "it", "its", "this", "that", "do", "does", "did", "can", "could", "would",
            "will", "please", "with", "about", "so", "if", "as", "by", "from", "there", "some", "any");

    private TextProcessor() { }

    /** Returns the processed (stemmed, stop-word-free) tokens of the text. */
    public static List<String> process(String text) {
        List<String> tokens = new ArrayList<>();
        String cleaned = text.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9+#\\s]", " ");
        for (String word : cleaned.split("\\s+")) {
            if (word.isBlank() || STOP_WORDS.contains(word)) continue;
            tokens.add(stem(word));
        }
        return tokens;
    }

    /** A small suffix-stripping stemmer (good enough for FAQ matching). */
    static String stem(String w) {
        if (w.length() <= 3) return w;
        if (w.endsWith("ies") && w.length() > 4) return w.substring(0, w.length() - 3) + "y";
        if (w.endsWith("sses") || w.endsWith("ches") || w.endsWith("shes") || w.endsWith("xes")) {
            return w.substring(0, w.length() - 2);
        }
        if (w.endsWith("ing") && w.length() > 5) return w.substring(0, w.length() - 3);
        if (w.endsWith("ed") && w.length() > 4) return w.substring(0, w.length() - 2);
        if (w.endsWith("s") && !w.endsWith("ss") && !w.endsWith("us")) return w.substring(0, w.length() - 1);
        return w;
    }
}
