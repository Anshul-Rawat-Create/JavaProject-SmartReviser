package com.smartreviser.model;

public class Attempt {
    private String  attemptId;
    private String  userId;
    private String  questionId;
    private char    selectedOption;
    private boolean isCorrect;
    private int     scoreAwarded;
    private String  attemptedAt;
    private String  sessionDate;

    public Attempt() {}

    public Attempt(String attemptId, String userId, String questionId,
                   char selectedOption, boolean isCorrect,
                   int scoreAwarded, String attemptedAt, String sessionDate) {
        this.attemptId      = attemptId;
        this.userId         = userId;
        this.questionId     = questionId;
        this.selectedOption = selectedOption;
        this.isCorrect      = isCorrect;
        this.scoreAwarded   = scoreAwarded;
        this.attemptedAt    = attemptedAt;
        this.sessionDate    = sessionDate;
    }

    public String  getAttemptId()      { return attemptId; }
    public String  getUserId()         { return userId; }
    public String  getQuestionId()     { return questionId; }
    public char    getSelectedOption() { return selectedOption; }
    public boolean isCorrect()         { return isCorrect; }
    public int     getScoreAwarded()   { return scoreAwarded; }
    public String  getAttemptedAt()    { return attemptedAt; }
    public String  getSessionDate()    { return sessionDate; }

    public void setAttemptId(String attemptId)           { this.attemptId = attemptId; }
    public void setUserId(String userId)                 { this.userId = userId; }
    public void setQuestionId(String questionId)         { this.questionId = questionId; }
    public void setSelectedOption(char selectedOption)   { this.selectedOption = selectedOption; }
    public void setCorrect(boolean correct)              { this.isCorrect = correct; }
    public void setScoreAwarded(int scoreAwarded)        { this.scoreAwarded = scoreAwarded; }
    public void setAttemptedAt(String attemptedAt)       { this.attemptedAt = attemptedAt; }
    public void setSessionDate(String sessionDate)       { this.sessionDate = sessionDate; }

    @Override
    public String toString() {
        return "Attempt{id='" + attemptId + "', userId='" + userId +
               "', questionId='" + questionId + "', correct=" + isCorrect +
               ", score=" + scoreAwarded + "}";
    }
}
