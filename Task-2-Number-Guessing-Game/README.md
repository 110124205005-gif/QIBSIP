# NUMBER QUEST

**Guess the Number. Beat Your Best.**

[![Java](https://img.shields.io/badge/Java-17%2B-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)](https://www.oracle.com/java/)
[![Java Swing](https://img.shields.io/badge/GUI-Java%20Swing-007396?style=for-the-badge&logo=java&logoColor=white)](https://docs.oracle.com/javase/tutorial/uiswing/)
[![Internship](https://img.shields.io/badge/Internship-Task%202-6f42c1?style=for-the-badge)]()
[![Status](https://img.shields.io/badge/Build-Passing-2ea44f?style=for-the-badge)]()

---

## 1. Project Overview

**Number Quest** is a desktop-based Number Guessing Game built with **Java** and **Java Swing** as part of **Internship Task 2**. The application challenges players to deduce a randomly generated secret number within a limited number of attempts across three selectable difficulty tiers. Designed with a dark-themed, responsive Swing interface, it provides real-time feedback, visual attempt progress tracking, best-score persistence within the session, and a live round history panel.

---

## 2. Project Objective

- Build an engaging, interactive desktop game using core Java and the Swing GUI toolkit.
- Implement clean event-driven programming with `ActionListener` and Swing components.
- Enforce robust user input validation and clear feedback dialogs (`JOptionPane`).
- Track player performance across rounds using attempt counters, a progress bar, best-score comparison, and a scrollable round history log.

---

## 3. Features

- **Random Number Generation**: Generates a fresh secret target number each round using `java.util.Random`.
- **Three Difficulty Levels**: Switch seamlessly between **Easy**, **Medium**, and **Hard** modes via a `JComboBox` selector.
- **Directional Hints**: Provides immediate **"TOO HIGH! Try Lower."** and **"TOO LOW! Try Higher."** feedback after each incorrect guess.
- **Correct Answer Detection**: Highlights winning guesses in green, updates the best score if beaten, and records the round outcome.
- **Maximum Attempt Limitation**: Enforces a strict attempt cap per difficulty level and reveals the secret number if attempts run out.
- **Remaining Attempts Counter & Progress Bar**: Displays `Attempts Used` and `Remaining` alongside a live `JProgressBar`.
- **Play Again Option**: Disables guessing at round end and enables the **PLAY AGAIN** button to start the next round.
- **Best Score Tracking**: Tracks the fewest attempts taken to win across the current session.
- **Round History**: Logs every completed round (Win/Loss, attempts used, or target number) in a dedicated scrollable `JTextArea`.
- **Input Validation**: Rejects empty inputs, non-numeric text, and out-of-range numbers with informative `JOptionPane` alerts without consuming an attempt.
- **Dark-Themed Swing GUI**: Styled with custom navy/slate panels, purple accent buttons, centered typography, and `Enter`-key submission support.

---

## 4. Difficulty Levels

| Difficulty | Number Range | Maximum Attempts | Challenge Profile |
| :--- | :---: | :---: | :--- |
| **Easy** | `1 – 50` | `10` | Ideal for casual play and warm-up rounds |
| **Medium** | `1 – 100` | `7` | Balanced standard challenge |
| **Hard** | `1 – 200` | `5` | High-stakes precision guessing |

---

## 5. Technologies Used

| Category | Technology |
| :--- | :--- |
| **Programming Language** | Java (JDK 17+) |
| **GUI Framework** | Java Swing (`javax.swing.*`) & AWT (`java.awt.*`) |
| **Core Utilities** | `java.util.Random`, `java.util.ArrayList` |
| **Documentation** | Markdown, PDF Project Report |
| **Version Control** | Git & GitHub |

---

## 6. Project Folder Structure

```text
Task-2-Number-Guessing-Game/
│
├── src/
│   └── NumberGuessingGame.java
│
├── screenshots/
│   ├── game-home.png
│   └── correct-answer.png
│
├── documentation/
│   └── Number_Quest_Project_Report.pdf
│
├── README.md
└── .gitignore
```

---

## 7. Application Screenshots

> Screenshots below are captured from actual executions of `NumberGuessingGame.java`.

### Game Home Screen
![Game Home](./screenshots/game-home.png)

### Correct Answer, Win State & Round History
![Correct Answer and Round History](./screenshots/correct-answer.png)

---

## 8. Installation Requirements

- **Java Development Kit (JDK)**: Version 8 or higher (verified on **OpenJDK 17.0.21**).
- **Operating System**: Windows, macOS, or Linux with desktop/GUI support.
- **Terminal / IDE**: Command Prompt, PowerShell, Terminal, IntelliJ IDEA, Eclipse, or VS Code.

Verify your Java installation:

```bash
java -version
javac -version
```

---

## 9. How to Run the Application

1. **Navigate to the source directory:**
   ```bash
   cd Task-2-Number-Guessing-Game/src
   ```

2. **Compile the Java source file:**
   ```bash
   javac NumberGuessingGame.java
   ```

3. **Run the application:**
   ```bash
   java NumberGuessingGame
   ```

---

## 10. How to Play

1. Launch **Number Quest**.
2. Choose a difficulty level (**Easy**, **Medium**, or **Hard**) from the dropdown menu.
3. Read the displayed range (e.g., `1 to 50`) and enter a whole number into the input field.
4. Click **GUESS NOW** or press **Enter** to submit your guess.
5. Follow the hint (**Too High** or **Too Low**) and watch your remaining attempts and progress bar.
6. Guess the secret number before running out of attempts to win and set a new **Best Score**.
7. Click **PLAY AGAIN** to start the next round and view your past results in the **Round History** panel.

---

## 11. Game Workflow

```text
[Start Application]
        │
        ▼
[Select Difficulty (Easy / Medium / Hard)]
        │
        ▼
[Generate Secret Target Number & Reset Attempts]
        │
        ▼
[Player Enters Guess] ──(Invalid Input)──► [Show Validation Alert] ──┐
        │                                                            │
   (Valid Input)                                                     │
        │                                                            │
        ▼                                                            │
[Increment Attempts]                                                 │
        │                                                            │
        ├──► (Guess == Target) ──► [Display Win & Update Best Score] │
        │                                  │                         │
        ├──► (Attempts >= Max) ──► [Display Loss & Reveal Number]    │
        │                                  │                         │
        └──► (Too High / Too Low) ─────────┴─────────────────────────┘
                                           │
                                           ▼
                              [Log to Round History]
                                           │
                                           ▼
                                 [Click PLAY AGAIN]
```

---

## 12. Java Concepts Used

- **Object-Oriented Programming (OOP)**: `NumberGuessingGame` extends `JFrame`, encapsulating game state and UI behavior.
- **Swing GUI Components**: `JFrame`, `JPanel`, `JLabel`, `JTextField`, `JButton`, `JComboBox`, `JProgressBar`, `JTextArea`, `JScrollPane`, `JOptionPane`.
- **Layout Managers**: `BorderLayout`, `GridLayout`, and `BoxLayout` with `EmptyBorder` and `Box.createVerticalStrut` spacing.
- **Event-Driven Programming**: Lambda-based `ActionListener`s on `difficultyBox`, `guessButton`, `guessField`, and `replayButton`.
- **Thread-Safe UI Initialization**: `SwingUtilities.invokeLater(...)` inside `main`.
- **Exception Handling**: `try-catch (NumberFormatException)` for safe integer parsing.
- **Collections & Utilities**: `ArrayList<String>` for round history and `Random` for target number generation.

---

## 13. Future Enhancements

- Persist **Best Score** and **Round History** to a local file or database across sessions.
- Add sound effects and subtle animations for wins, losses, and hints.
- Include a **Custom Difficulty** option where players define their own min/max range and attempt limit.
- Add a **Scoreboard / Points System** weighted by difficulty and remaining attempts.
- Provide a **Clear History** button and Light/Dark theme toggle.

---

## 14. Author Information

- **Project**: Number Quest – Java Number Guessing Game (Internship Task 2)
- **GitHub**: [https://github.com/110124205005-gif](https://github.com/110124205005-gif)
- **Repository**: [https://github.com/110124205005-gif/QIBSIP](https://github.com/110124205005-gif/QIBSIP)

---

*For complete technical documentation, test cases, and architecture details, see [Number_Quest_Project_Report.pdf](./documentation/Number_Quest_Project_Report.pdf).*
