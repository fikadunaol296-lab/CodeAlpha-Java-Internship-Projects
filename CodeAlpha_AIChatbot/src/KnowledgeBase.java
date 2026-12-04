import java.util.ArrayList;
import java.util.List;

/**
 * The chatbot's training data: each intent has example phrases (used to train the
 * similarity model) and possible responses. Placeholders: {name}, {time}, {date}.
 */
public class KnowledgeBase {

    /** One topic the bot understands. */
    public static class Intent {
        private final String name;
        private final List<String> examples;
        private final List<String> responses;

        public Intent(String name, List<String> examples, List<String> responses) {
            this.name = name;
            this.examples = examples;
            this.responses = responses;
        }

        public String getName() {
            return name;
        }

        public List<String> getExamples() {
            return examples;
        }

        public List<String> getResponses() {
            return responses;
        }
    }

    private final List<Intent> intents = new ArrayList<>();

    public List<Intent> getIntents() {
        return intents;
    }

    public void add(String name, List<String> examples, List<String> responses) {
        intents.add(new Intent(name, new ArrayList<>(examples), new ArrayList<>(responses)));
    }

    /** Built-in knowledge: small talk, the CodeAlpha internship FAQ and core Java concepts. */
    public static KnowledgeBase defaults() {
        KnowledgeBase kb = new KnowledgeBase();

        // ---- Small talk ----
        kb.add("greeting",
                List.of("hello", "hi", "hey", "good morning", "good afternoon", "good evening", "greetings", "hi there"),
                List.of("Hi {name}! How can I help you today?", "Hello {name}! Ask me about the internship or Java.",
                        "Hey {name}! What would you like to know?"));
        kb.add("how_are_you",
                List.of("how are you", "how are you doing", "how is it going", "how do you feel", "are you okay"),
                List.of("I'm doing great, thanks for asking! How about you?",
                        "All systems running smoothly. How can I help?"));
        kb.add("bot_name",
                List.of("what is your name", "who are you", "tell me your name", "what are you called", "are you a robot"),
                List.of("I'm CodeBot, a Java chatbot built for the CodeAlpha internship.",
                        "My name is CodeBot. I answer questions about the internship and Java."));
        kb.add("creator",
                List.of("who made you", "who created you", "who built you", "who programmed you", "how were you made"),
                List.of("I was written in Java using simple NLP: tokenizing, stemming and TF-IDF similarity matching."));
        kb.add("thanks",
                List.of("thanks", "thank you", "thanks a lot", "many thanks", "i appreciate it", "great thanks"),
                List.of("You're welcome!", "Happy to help!", "Anytime!"));
        kb.add("time",
                List.of("what time is it", "tell me the time", "current time", "what is the time now"),
                List.of("The time is {time}."));
        kb.add("date",
                List.of("what is the date today", "what day is it", "today's date", "tell me the date", "what is today"),
                List.of("Today is {date}."));
        kb.add("joke",
                List.of("tell me a joke", "say something funny", "make me laugh", "do you know any jokes", "joke please"),
                List.of("Why do Java developers wear glasses? Because they don't C#!",
                        "There are 10 kinds of people: those who understand binary and those who don't.",
                        "A programmer's wife says: 'Buy milk, and if they have eggs, get 12.' He returns with 12 milk cartons."));
        kb.add("help",
                List.of("help", "what can you do", "what can i ask you", "how can you help me", "show me topics", "commands"),
                List.of("I can answer questions about the CodeAlpha internship (tasks, certificate, submission, GitHub, "
                        + "LinkedIn) and Java basics (OOP, collections, JVM, exceptions, threads). "
                        + "You can also teach me: learn <question> = <answer>"));
        kb.add("goodbye",
                List.of("bye", "goodbye", "see you later", "see you", "exit", "quit", "talk to you later"),
                List.of("Goodbye {name}! Good luck with your projects!", "See you later! Happy coding!"));

        // ---- CodeAlpha internship FAQ ----
        kb.add("what_is_codealpha",
                List.of("what is codealpha", "tell me about codealpha", "who is codealpha", "about the internship",
                        "what is this internship about", "internship overview"),
                List.of("CodeAlpha is a software development company. Its Java internship covers Java fundamentals, "
                        + "data structures, multithreading, file handling and frameworks like Spring and Hibernate, "
                        + "through real-world projects with mentorship."));
        kb.add("tasks",
                List.of("what are the tasks", "which projects do i have to do", "list the internship tasks",
                        "what projects are available", "task list", "how many tasks must i complete",
                        "how many projects are required"),
                List.of("This repository contains four Java projects: Student Grade Tracker, Stock Trading Platform, AI Chatbot and "
                        + "Hotel Reservation System. Check your current internship instructions for how many you must complete."));
        kb.add("certificate",
                List.of("do i get a certificate", "how do i get the certificate", "certificate eligibility",
                        "will i receive a completion certificate", "what are the internship perks", "what do i get"),
                List.of("Certificate eligibility and other benefits depend on your current internship instructions. "
                        + "Complete the assigned projects and check the official submission guidelines for requirements."));
        kb.add("submission",
                List.of("how do i submit my task", "where do i submit", "submission form", "how to submit the project",
                        "submit my work"),
                List.of("Submit only through the submission form that is shared in your WhatsApp group, and follow "
                        + "its instructions carefully."));
        kb.add("github",
                List.of("how do i upload to github", "github repository name", "what should the repo be called",
                        "where do i upload the source code", "github"),
                List.of("Upload your complete source code to GitHub in a repository named CodeAlpha_ProjectName, "
                        + "for example CodeAlpha_StudentGradeTracker."));
        kb.add("linkedin",
                List.of("linkedin post", "what do i post on linkedin", "linkedin video", "share on linkedin",
                        "do i need to post a video"),
                List.of("Share your internship status on LinkedIn tagging @CodeAlpha, and post a video explanation "
                        + "of your project with the GitHub repo link."));
        kb.add("contact",
                List.of("how can i contact codealpha", "contact information", "support email", "whatsapp number",
                        "how do i reach support"),
                List.of("You can email support@codealpha.tech or visit codealpha.tech."));

        // ---- Java concepts ----
        kb.add("what_is_java",
                List.of("what is java", "tell me about java", "why use java", "explain java"),
                List.of("Java is a popular, object-oriented, platform-independent language. Code compiles to bytecode "
                        + "that runs on the JVM, so it works on any operating system with a JVM."));
        kb.add("jvm_jdk_jre",
                List.of("what is the jvm", "difference between jdk jre and jvm", "what is jdk", "what is jre",
                        "java virtual machine"),
                List.of("JVM runs bytecode. JRE = JVM + core libraries. JDK = JRE + development tools like javac."));
        kb.add("oop",
                List.of("what is oop", "explain object oriented programming", "oop concepts", "pillars of oop"),
                List.of("OOP has four pillars: encapsulation (hide data behind methods), inheritance (reuse a parent "
                        + "class), polymorphism (one interface, many behaviours) and abstraction (expose only essentials)."));
        kb.add("inheritance",
                List.of("what is inheritance", "explain inheritance", "what does extends do"),
                List.of("Inheritance lets a class (subclass) reuse fields and methods of another class (superclass) "
                        + "using the extends keyword."));
        kb.add("polymorphism",
                List.of("what is polymorphism", "explain polymorphism", "method overloading vs overriding"),
                List.of("Polymorphism means the same method call behaves differently depending on the object. "
                        + "Overloading = same name, different parameters (compile time). "
                        + "Overriding = subclass replaces a parent method (runtime)."));
        kb.add("interface_abstract",
                List.of("interface vs abstract class", "difference between interface and abstract class",
                        "what is an interface", "what is an abstract class"),
                List.of("An interface defines a contract that classes implement (a class can implement many). "
                        + "An abstract class can hold state and partial implementation, but a class extends only one."));
        kb.add("arraylist_array",
                List.of("array vs arraylist", "difference between array and arraylist", "what is an arraylist",
                        "when to use arraylist"),
                List.of("An array has a fixed size. An ArrayList grows and shrinks dynamically and offers methods like "
                        + "add, remove and contains, but stores objects, not primitives."));
        kb.add("exceptions",
                List.of("what is an exception", "how does exception handling work", "try catch finally",
                        "checked vs unchecked exceptions"),
                List.of("Exceptions signal errors at runtime. Use try/catch/finally to handle them. Checked exceptions "
                        + "must be declared or caught; unchecked ones (RuntimeException) need not be."));
        kb.add("threads",
                List.of("what is multithreading", "how do threads work in java", "what is a thread",
                        "how to create a thread"),
                List.of("Multithreading runs tasks concurrently. Create threads by extending Thread, implementing "
                        + "Runnable, or using an ExecutorService. Use synchronized or locks to protect shared data."));
        kb.add("collections",
                List.of("what is the collections framework", "list vs set vs map", "difference between hashmap and arraylist",
                        "java collections"),
                List.of("The Collections Framework gives ready-made data structures: List (ordered, duplicates OK), "
                        + "Set (no duplicates) and Map (key-value pairs), e.g. ArrayList, HashSet, HashMap."));
        return kb;
    }
}
