package com.weber.cs3230;

import java.util.List;
import java.util.Random;

public abstract class AnswerGenerator {
    protected static final Random RANDOM = new Random();

    public abstract List<String> getAnswers(AlexaIntent intent);

    public String generateAnswer(AlexaIntent intent) throws NoAvailableAnswerException {
        List<String> answers = getAnswers(intent);
        if (answers.isEmpty()) {
            throw new NoAvailableAnswerException(intent);
        }
        return answers.get(RANDOM.nextInt(answers.size()));
    }
}
