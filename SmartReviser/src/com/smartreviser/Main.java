package com.smartreviser;

import com.smartreviser.csv.UserDAO;
import com.smartreviser.service.AuthService;
import com.smartreviser.ui.LoginFrame;

import javax.swing.*;

public class Main {

    public static void main(String[] args) {
        // Use system look-and-feel as a base; our custom colours override everything
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) {}

        // Remove default button focus rectangle (visual noise)
        UIManager.put("Button.focus", new java.awt.Color(0, 0, 0, 0));

        // Wire up shared services
        UserDAO     userDAO     = new UserDAO();
        AuthService authService = new AuthService(userDAO);

        // Seed sample questions if the question bank is empty
        seedQuestionsIfEmpty();

        // Launch
        SwingUtilities.invokeLater(() -> {
            LoginFrame frame = new LoginFrame(authService);
            frame.setVisible(true);
        });
    }

    // --------------------------------------------------------- sample data

    /**
     * Populates questions.csv with a starter set of 15 questions
     * (5 C, 5 C++, 5 Java) so the app is playable immediately.
     *
     * Each line: question_id,language,topic,difficulty,question_text,
     *            option_a,option_b,option_c,option_d,correct_option,explanation
     */
    private static void seedQuestionsIfEmpty() {
        com.smartreviser.csv.QuestionDAO qDao = new com.smartreviser.csv.QuestionDAO();
        if (!qDao.findAll().isEmpty()) return; // already seeded

        com.smartreviser.model.Question[] questions = {

            // ── Java ──────────────────────────────────────────────────────────
            q("j001","Java","OOP","Easy",
              "Which keyword is used to inherit a class in Java?",
              "extends","implements","super","this",'A',
              "'extends' is used for class inheritance in Java."),

            q("j002","Java","OOP","Medium",
              "Which of the following is NOT a pillar of OOP?",
              "Encapsulation","Polymorphism","Compilation","Abstraction",'C',
              "Compilation is not an OOP pillar. The four pillars are Encapsulation, Abstraction, Inheritance, Polymorphism."),

            q("j003","Java","Data Types","Easy",
              "What is the default value of a boolean variable in Java?",
              "true","false","0","null",'B',
              "The default value of a boolean in Java is false."),

            q("j004","Java","Collections","Medium",
              "Which Java collection maintains insertion order and allows duplicates?",
              "HashSet","TreeSet","ArrayList","HashMap",'C',
              "ArrayList maintains insertion order and allows duplicate elements."),

            q("j005","Java","Exception Handling","Hard",
              "Which clause is always executed whether an exception is thrown or not?",
              "catch","finally","throws","throw",'B',
              "The 'finally' block always executes regardless of whether an exception occurred."),

            // ── C ─────────────────────────────────────────────────────────────
            q("c001","C","Pointers","Easy",
              "Which operator is used to get the address of a variable in C?",
              "&","*","->",".",'A',
              "The '&' (address-of) operator returns the memory address of a variable."),

            q("c002","C","Arrays","Easy",
              "Array indexing in C starts from?",
              "1","0","-1","Depends on compiler",'B',
              "Array indices in C (and most languages) start from 0."),

            q("c003","C","Pointers","Medium",
              "What does the expression *ptr++ do?",
              "Increments ptr then dereferences","Dereferences ptr then increments ptr",
              "Dereferences ptr then increments value","Causes compile error",'B',
              "Post-increment has lower precedence; the pointer is dereferenced first, then incremented."),

            q("c004","C","Memory","Hard",
              "Which function is used to allocate memory and also initialise it to zero?",
              "malloc","calloc","realloc","alloc",'B',
              "'calloc' allocates memory and initialises every byte to zero."),

            q("c005","C","Strings","Medium",
              "Which function is used to find the length of a string in C?",
              "len()","length()","strlen()","size()",'C',
              "strlen() from <string.h> returns the number of characters before the null terminator."),

            // ── C++ ───────────────────────────────────────────────────────────
            q("cpp001","C++","OOP","Easy",
              "Which concept allows a function to have multiple forms in C++?",
              "Encapsulation","Polymorphism","Inheritance","Abstraction",'B',
              "Polymorphism allows functions / operators to have different behaviors based on context."),

            q("cpp002","C++","OOP","Medium",
              "A pure virtual function in C++ is declared using?",
              "virtual func() = 0","abstract func()","pure func()","virtual func() {}",'A',
              "A pure virtual function is declared by assigning = 0 in the declaration."),

            q("cpp003","C++","Memory","Medium",
              "Which operator should be used to deallocate memory allocated with 'new[]'?",
              "free()","delete","delete[]","dealloc",'C',
              "'delete[]' must be used to free arrays allocated with 'new[]'."),

            q("cpp004","C++","STL","Hard",
              "Which STL container provides O(1) average-case insertion and lookup?",
              "std::vector","std::list","std::unordered_map","std::map",'C',
              "std::unordered_map uses hashing and provides O(1) average for insert/lookup."),

            q("cpp005","C++","Basics","Easy",
              "What is the correct syntax to declare a reference variable in C++?",
              "int *ref = x","int &ref = x","int ref& = x","ref int = x",'B',
              "A reference is declared using '&' between the type and the variable name.")
        };

        for (com.smartreviser.model.Question q : questions) {
            qDao.save(q);
        }

        System.out.println("[Main] Seeded " + questions.length + " sample questions.");
    }

    private static com.smartreviser.model.Question q(
            String id, String lang, String topic, String diff,
            String text, String a, String b, String c, String d,
            char correct, String explanation) {
        return new com.smartreviser.model.Question(
            id, lang, topic, diff, text, a, b, c, d, correct, explanation
        );
    }
}
