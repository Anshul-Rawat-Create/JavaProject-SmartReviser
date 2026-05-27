package com.smartreviser.model;

public class Question {
    private String questionId;
    private String language;
    private String topic;
    private String difficulty;
    private String questionText;
    private String optionA;
    private String optionB;
    private String optionC;
    private String optionD;
    private char   correctOption;
    private String explanation;

    public Question() {}

    public Question(String questionId, String language, String topic,
                    String difficulty, String questionText,
                    String optionA, String optionB, String optionC, String optionD,
                    char correctOption, String explanation) {
        this.questionId    = questionId;
        this.language      = language;
        this.topic         = topic;
        this.difficulty    = difficulty;
        this.questionText  = questionText;
        this.optionA       = optionA;
        this.optionB       = optionB;
        this.optionC       = optionC;
        this.optionD       = optionD;
        this.correctOption = correctOption;
        this.explanation   = explanation;
    }

    public String getQuestionId()    { return questionId; }
    public String getLanguage()      { return language; }
    public String getTopic()         { return topic; }
    public String getDifficulty()    { return difficulty; }
    public String getQuestionText()  { return questionText; }
    public String getOptionA()       { return optionA; }
    public String getOptionB()       { return optionB; }
    public String getOptionC()       { return optionC; }
    public String getOptionD()       { return optionD; }
    public char   getCorrectOption() { return correctOption; }
    public String getExplanation()   { return explanation; }

    public void setQuestionId(String questionId)       { this.questionId = questionId; }
    public void setLanguage(String language)           { this.language = language; }
    public void setTopic(String topic)                 { this.topic = topic; }
    public void setDifficulty(String difficulty)       { this.difficulty = difficulty; }
    public void setQuestionText(String questionText)   { this.questionText = questionText; }
    public void setOptionA(String optionA)             { this.optionA = optionA; }
    public void setOptionB(String optionB)             { this.optionB = optionB; }
    public void setOptionC(String optionC)             { this.optionC = optionC; }
    public void setOptionD(String optionD)             { this.optionD = optionD; }
    public void setCorrectOption(char correctOption)   { this.correctOption = correctOption; }
    public void setExplanation(String explanation)     { this.explanation = explanation; }

    /** Returns the text of the given option letter (A/B/C/D). */
    public String getOptionText(char option) {
        switch (Character.toUpperCase(option)) {
            case 'A': return optionA;
            case 'B': return optionB;
            case 'C': return optionC;
            case 'D': return optionD;
            default:  return "";
        }
    }

    @Override
    public String toString() {
        return "Question{id='" + questionId + "', language='" + language +
               "', topic='" + topic + "', difficulty='" + difficulty + "'}";
    }
}
