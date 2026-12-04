import java.nio.file.Files;
import java.nio.file.Path;

/** Dependency-free checks for intent matching, memory and learning. */
public class ChatbotTest {
    public static void main(String[] args) throws Exception {
        Path directory = Files.createTempDirectory("chatbot-test-");
        Path learned = directory.resolve("learned.txt");
        int examples = 0;
        try {
            Chatbot bot = new Chatbot(learned);
            for (KnowledgeBase.Intent expected : KnowledgeBase.defaults().getIntents()) {
                for (String example : expected.getExamples()) {
                    KnowledgeBase.Intent actual = bot.findBestIntent(example);
                    check(actual != null && actual.getName().equals(expected.getName()),
                            "example should match intent " + expected.getName() + ": " + example);
                    examples++;
                }
            }

            check(bot.reply("my name is Ada").contains("Ada"), "bot should remember a supplied name");
            check(bot.reply("what is my name").contains("Ada"), "bot should recall the name");
            check(bot.reply("a completely unknown phrase about moon cheese").contains("not sure"),
                    "unknown question should use fallback response");
            check(bot.reply("learn what is the capital of sampleland = Sample City").contains("remember"),
                    "bot should accept a learned answer");
            check(new Chatbot(learned).reply("what is the capital of sampleland").contains("Sample City"),
                    "learned answer should persist across sessions");
            bot.reply("goodbye");
            check(bot.isFinished(), "goodbye should finish the conversation");
        } finally {
            try (var paths = Files.walk(directory)) {
                paths.sorted((a, b) -> b.compareTo(a)).forEach(path -> {
                    try { Files.deleteIfExists(path); }
                    catch (Exception e) { throw new RuntimeException(e); }
                });
            }
        }
        System.out.println("ChatbotTest: all checks passed (" + examples + " built-in examples)");
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
