import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Chatbot engine. User input is tokenized and stemmed, turned into a TF-IDF vector and compared
 * (cosine similarity) with every example phrase in the knowledge base. The best-matching intent
 * above a threshold supplies the answer. The bot also remembers the user's name and can learn
 * new question/answer pairs, which are saved to a file.
 */
public class Chatbot {
    private static final double THRESHOLD = 0.45;
    private static final Path LEARNED_FILE = Paths.get("chatbot_learned.txt");
    private static final Pattern NAME_PATTERN =
            Pattern.compile("(?i)^(?:my name is|call me)\\s+([A-Za-z][A-Za-z'-]*)\\b");
    private static final Pattern NON_NAME_REQUEST_PATTERN =
            Pattern.compile("(?i)\\bcall me (?:later|back|again|tomorrow)\\b");
    private static final Set<String> NON_NAME_VALUES = Set.of(
            "later", "back", "again", "tomorrow", "please", "maybe", "when");
    private static final Pattern LEARN_PATTERN =
            Pattern.compile("(?is)^learn\\s+(.+?)\\s*=\\s*(.+)$");

    /** An example phrase with its weighted term vector. */
    private record Phrase(KnowledgeBase.Intent intent, Map<String, Double> vector, double norm) { }

    private final KnowledgeBase kb = KnowledgeBase.defaults();
    private final Random random = new Random();
    private final List<Phrase> index = new ArrayList<>();
    private final Map<String, Double> idf = new HashMap<>();
    private final Path learnedFile;

    private String userName = null;
    private boolean finished = false;
    private int learnedCount = 0;

    public Chatbot() {
        this(LEARNED_FILE);
    }

    public Chatbot(Path learnedFile) {
        this.learnedFile = learnedFile;
        loadLearned();
        rebuildIndex();
    }

    public boolean isFinished() {
        return finished;
    }

    /** Produces the bot's reply to one user message. */
    public String reply(String input) {
        if (input == null || input.isBlank()) {
            return "Say something and I'll do my best to answer!";
        }
        String text = input.trim();

        if (NON_NAME_REQUEST_PATTERN.matcher(text).find()) {
            return "I'm not sure I understand. Try asking about the internship tasks, certificate, GitHub, "
                    + "or Java concepts. Type 'help' for ideas, or teach me: learn <question> = <answer>";
        }

        Matcher learn = LEARN_PATTERN.matcher(text);
        if (learn.matches()) {
            return learn(learn.group(1).trim(), learn.group(2).trim());
        }

        Matcher nameMatch = NAME_PATTERN.matcher(text);
        if (nameMatch.lookingAt() && !NON_NAME_VALUES.contains(nameMatch.group(1).toLowerCase(Locale.ROOT))) {
            String n = nameMatch.group(1);
            userName = Character.toUpperCase(n.charAt(0)) + n.substring(1);
            return "Nice to meet you, " + userName + "!";
        }

        String lower = text.toLowerCase(Locale.ROOT);
        if (lower.matches(".*\\b(what is|what's|tell me) my name\\b.*") || lower.matches(".*\\bwho am i\\b.*")) {
            return userName == null
                    ? "I don't know your name yet. Tell me with: my name is <name>"
                    : "Your name is " + userName + ".";
        }

        KnowledgeBase.Intent best = findBestIntent(text);
        if (best == null) {
            return "I'm not sure I understand. Try asking about the internship tasks, certificate, GitHub, "
                    + "or Java concepts. Type 'help' for ideas, or teach me: learn <question> = <answer>";
        }
        if (best.getName().equals("goodbye")) {
            finished = true;
        }
        List<String> responses = best.getResponses();
        return fill(responses.get(random.nextInt(responses.size())));
    }

    /** Returns the intent whose example phrase is most similar to the text, or null if none is close enough. */
    KnowledgeBase.Intent findBestIntent(String text) {
        List<String> tokens = TextProcessor.process(text);
        Map<String, Double> query = vectorize(tokens);
        if (query.isEmpty()) return null;
        long unknownTerms = tokens.stream().filter(token -> !idf.containsKey(token)).count();
        double maxIdf = Math.log(index.size() + 1.0) + 1.0;
        double knownNorm = norm(query);
        double queryNorm = Math.sqrt(knownNorm * knownNorm + unknownTerms * maxIdf * maxIdf);
        if (queryNorm == 0) return null;

        double bestScore = 0;
        KnowledgeBase.Intent bestIntent = null;
        for (Phrase p : index) {
            if (p.norm() == 0) continue;
            double dot = 0;
            for (Map.Entry<String, Double> e : query.entrySet()) {
                Double w = p.vector().get(e.getKey());
                if (w != null) dot += e.getValue() * w;
            }
            double score = dot / (queryNorm * p.norm());
            if (score > bestScore) {
                bestScore = score;
                bestIntent = p.intent();
            }
        }
        return bestScore >= THRESHOLD ? bestIntent : null;
    }

    private String fill(String response) {
        if (userName == null) {
            response = response.replace(" {name}", "").replace("{name}", "there");
        }
        return response
                .replace("{name}", userName == null ? "there" : userName)
                .replace("{time}", LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm")))
                .replace("{date}", LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", Locale.ENGLISH)));
    }

    // ---------------- Learning ----------------

    private String learn(String question, String answer) {
        if (TextProcessor.process(question).isEmpty()
                || question.replaceAll("[^A-Za-z0-9]", "").length() < 3
                || answer.replaceAll("[^A-Za-z0-9]", "").length() < 2) {
            return "That question or answer is too short for me to learn from.";
        }
        kb.add("learned" + (++learnedCount), List.of(question), List.of(answer));
        rebuildIndex();
        try {
            String line = question.replace('\t', ' ').replace('\n', ' ') + "\t"
                    + answer.replace('\t', ' ').replace('\n', ' ') + System.lineSeparator();
            Files.writeString(learnedFile, line, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException e) {
            return "I learned it for this session, but could not save it: " + e.getMessage();
        }
        return "Got it! I'll remember that.";
    }

    private void loadLearned() {
        if (!Files.exists(learnedFile)) return;
        try {
            for (String line : Files.readAllLines(learnedFile)) {
                String[] parts = line.split("\t", 2);
                if (parts.length == 2 && !parts[0].isBlank() && !parts[1].isBlank()) {
                    kb.add("learned" + (++learnedCount), List.of(parts[0]), List.of(parts[1]));
                }
            }
        } catch (IOException e) {
            System.out.println("Could not read learned answers: " + e.getMessage());
        }
    }

    // ---------------- TF-IDF model ----------------

    /** Computes IDF values over all example phrases and caches each phrase's vector. */
    private void rebuildIndex() {
        index.clear();
        idf.clear();

        List<KnowledgeBase.Intent> owners = new ArrayList<>();
        List<List<String>> tokenLists = new ArrayList<>();
        for (KnowledgeBase.Intent intent : kb.getIntents()) {
            for (String example : intent.getExamples()) {
                owners.add(intent);
                tokenLists.add(TextProcessor.process(example));
            }
        }

        Map<String, Integer> docFreq = new HashMap<>();
        for (List<String> tokens : tokenLists) {
            for (String t : new HashSet<>(tokens)) {
                docFreq.merge(t, 1, Integer::sum);
            }
        }
        int n = tokenLists.size();
        for (Map.Entry<String, Integer> e : docFreq.entrySet()) {
            idf.put(e.getKey(), Math.log((n + 1.0) / (e.getValue() + 1.0)) + 1.0);
        }

        for (int i = 0; i < n; i++) {
            Map<String, Double> vec = vectorize(tokenLists.get(i));
            index.add(new Phrase(owners.get(i), vec, norm(vec)));
        }
    }

    /** Builds a TF-IDF vector; words never seen in training are ignored. */
    private Map<String, Double> vectorize(List<String> tokens) {
        Map<String, Double> tf = new HashMap<>();
        for (String t : tokens) {
            if (idf.containsKey(t)) tf.merge(t, 1.0, Double::sum);
        }
        Map<String, Double> vec = new HashMap<>();
        for (Map.Entry<String, Double> e : tf.entrySet()) {
            vec.put(e.getKey(), e.getValue() * idf.get(e.getKey()));
        }
        return vec;
    }

    private static double norm(Map<String, Double> vec) {
        double sum = 0;
        for (double v : vec.values()) sum += v * v;
        return Math.sqrt(sum);
    }

    /** Words the bot knows, useful for tests. */
    Set<String> vocabulary() {
        return idf.keySet();
    }
}
