# CodeAlpha_AIChatbot

Java chatbot with simple NLP (CodeAlpha Java Internship, Task 3). It answers FAQs about the internship and core Java concepts.

## How it works
1. **Preprocessing** (`TextProcessor`): lower-casing, tokenizing, stop-word removal, suffix stemming
2. **Training data** (`KnowledgeBase`): intents, each with example phrases and responses
3. **Matching** (`Chatbot`): your message and every example phrase become TF-IDF vectors; cosine similarity picks the best intent. Below a threshold the bot admits it does not know
4. **Learning**: teach it new answers with `learn <question> = <answer>`; they are saved in `chatbot_learned.txt` and reloaded next time
5. **Memory**: say `my name is <name>` and it remembers you

## Interfaces
- Swing GUI chat window (default)
- Console mode: `--console` (also used automatically when no display is available)

## Run
Requires JDK 17 or newer.

```bash
mkdir out
javac -d out src/*.java
java -cp out Main              # GUI
java -cp out Main --console    # text mode
```

## Run checks

```powershell
$files = Get-ChildItem src\*.java, tests\*.java | ForEach-Object FullName
New-Item -ItemType Directory -Force out | Out-Null
javac -d out $files
java -ea -cp out ChatbotTest
```

## Try asking
- `how many tasks do I need to finish?`
- `will I get a certificate?`
- `difference between an array and an arraylist`
- `explain polymorphism`
- `learn what is the capital of kenya = Nairobi`
