import java.awt.GraphicsEnvironment;
import java.util.Scanner;

/** Entry point. Opens the GUI by default; use "--console" (or run without a display) for text mode. */
public class Main {
    public static void main(String[] args) {
        boolean console = false;
        for (String a : args) {
            if (a.equalsIgnoreCase("--console")) console = true;
        }
        if (console || GraphicsEnvironment.isHeadless()) {
            runConsole();
        } else {
            ChatGUI.launch();
        }
    }

    private static void runConsole() {
        Chatbot bot = new Chatbot();
        Scanner in = new Scanner(System.in);
        System.out.println("CodeBot: Hi! Ask me about the CodeAlpha internship or Java. Type 'help' for ideas.");
        while (!bot.isFinished()) {
            System.out.print("You: ");
            if (!in.hasNextLine()) break;
            String line = in.nextLine();
            System.out.println("CodeBot: " + bot.reply(line));
        }
    }
}
