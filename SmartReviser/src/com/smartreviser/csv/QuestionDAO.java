package com.smartreviser.csv;

import com.smartreviser.model.Question;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Data-access object for questions.csv.
 */
public class QuestionDAO {

    private static final String FILE_PATH = "data/questions.csv";

    private static final String[] HEADER = {
        "question_id", "language", "topic", "difficulty",
        "question_text", "option_a", "option_b", "option_c", "option_d",
        "correct_option", "explanation"
    };

    public QuestionDAO() {
        CSVHelper.initFile(FILE_PATH, HEADER);
    }

    // ------------------------------------------------------------------ read

    /** Returns all questions in the CSV. */
    public List<Question> findAll() {
        List<String[]> rows = CSVHelper.readAll(FILE_PATH);
        List<Question> questions = new ArrayList<>();
        for (String[] row : rows) {
            if (row.length < 11) continue;
            questions.add(rowToQuestion(row));
        }
        return questions;
    }

    /** Finds a question by its ID. Returns null if not found. */
    public Question findById(String questionId) {
        for (Question q : findAll()) {
            if (q.getQuestionId().equals(questionId)) return q;
        }
        return null;
    }

    /** Returns questions filtered by language (case-insensitive). */
    public List<Question> findByLanguage(String language) {
        return findAll().stream()
            .filter(q -> q.getLanguage().equalsIgnoreCase(language))
            .collect(Collectors.toList());
    }

    /** Returns questions filtered by topic (case-insensitive). */
    public List<Question> findByTopic(String topic) {
        return findAll().stream()
            .filter(q -> q.getTopic().equalsIgnoreCase(topic))
            .collect(Collectors.toList());
    }

    /** Returns questions filtered by difficulty (Easy / Medium / Hard). */
    public List<Question> findByDifficulty(String difficulty) {
        return findAll().stream()
            .filter(q -> q.getDifficulty().equalsIgnoreCase(difficulty))
            .collect(Collectors.toList());
    }

    /** Returns questions matching both language AND difficulty. */
    public List<Question> findByLanguageAndDifficulty(String language, String difficulty) {
        return findAll().stream()
            .filter(q -> q.getLanguage().equalsIgnoreCase(language)
                      && q.getDifficulty().equalsIgnoreCase(difficulty))
            .collect(Collectors.toList());
    }

    /** Returns all distinct languages present in the CSV. */
    public List<String> getDistinctLanguages() {
        return findAll().stream()
            .map(Question::getLanguage)
            .distinct()
            .sorted()
            .collect(Collectors.toList());
    }

    /** Returns all distinct topics for a given language. */
    public List<String> getDistinctTopics(String language) {
        return findAll().stream()
            .filter(q -> q.getLanguage().equalsIgnoreCase(language))
            .map(Question::getTopic)
            .distinct()
            .sorted()
            .collect(Collectors.toList());
    }

    // ----------------------------------------------------------------- write

    /** Saves a new question (appends). */
    public void save(Question q) {
        CSVHelper.appendRow(FILE_PATH, HEADER, questionToRow(q));
    }

    /** Updates an existing question by rewriting the file. */
    public void update(Question updated) {
        List<Question> all = findAll();
        List<String[]> rows = new ArrayList<>();
        for (Question q : all) {
            rows.add(q.getQuestionId().equals(updated.getQuestionId())
                ? questionToRow(updated) : questionToRow(q));
        }
        CSVHelper.writeAll(FILE_PATH, HEADER, rows);
    }

    // -------------------------------------------------------- row conversion

    private Question rowToQuestion(String[] row) {
        char correct = row[9].trim().isEmpty() ? 'A' : row[9].trim().toUpperCase().charAt(0);
        return new Question(
            row[0].trim(),   // question_id
            row[1].trim(),   // language
            row[2].trim(),   // topic
            row[3].trim(),   // difficulty
            row[4].trim(),   // question_text
            row[5].trim(),   // option_a
            row[6].trim(),   // option_b
            row[7].trim(),   // option_c
            row[8].trim(),   // option_d
            correct,         // correct_option
            row[10].trim()   // explanation
        );
    }

    private String[] questionToRow(Question q) {
        return new String[]{
            q.getQuestionId(),
            q.getLanguage(),
            q.getTopic(),
            q.getDifficulty(),
            q.getQuestionText(),
            q.getOptionA(),
            q.getOptionB(),
            q.getOptionC(),
            q.getOptionD(),
            String.valueOf(q.getCorrectOption()),
            q.getExplanation()
        };
    }
}
